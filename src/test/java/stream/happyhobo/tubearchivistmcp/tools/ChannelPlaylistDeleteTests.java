package stream.happyhobo.tubearchivistmcp.tools;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import com.sun.net.httpserver.HttpServer;
import io.modelcontextprotocol.spec.McpSchema.ElicitResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.ai.mcp.annotation.context.StructuredElicitResult;

import stream.happyhobo.tubearchivistmcp.client.TubeArchivistClient;
import stream.happyhobo.tubearchivistmcp.config.TubeArchivistProperties;
import stream.happyhobo.tubearchivistmcp.model.DeleteChannelResult;
import stream.happyhobo.tubearchivistmcp.model.DeletePlaylistResult;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ChannelPlaylistDeleteTests {

	private static final String CHANNEL =
			"{ \"channel_id\": \"UC123\", \"channel_name\": \"Test Channel\" }";

	private static final String PLAYLIST =
			"{ \"playlist_id\": \"PL123\", \"playlist_name\": \"My List\" }";

	private final List<String> requests = new CopyOnWriteArrayList<>();

	private HttpServer server;

	@AfterEach
	void stopServer() {
		if (this.server != null) {
			this.server.stop(0);
		}
	}

	@Test
	void deletesChannelOnlyAfterConfirmation() throws IOException {
		startServer();
		McpSyncRequestContext context = confirmedContext();

		DeleteChannelResult result = channelTools().deleteChannel(context, "UC123");

		assertThat(result.deleted()).isTrue();
		assertThat(result.channelId()).isEqualTo("UC123");
		assertThat(result.channelName()).isEqualTo("Test Channel");
		assertThat(this.requests).containsExactly("GET /api/channel/UC123/", "DELETE /api/channel/UC123/");
	}

	@Test
	void channelDeleteRefusedWhenClientCannotElicit() throws IOException {
		startServer();
		McpSyncRequestContext context = mock(McpSyncRequestContext.class);
		when(context.elicitEnabled()).thenReturn(false);

		assertThatThrownBy(() -> channelTools().deleteChannel(context, "UC123"))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("does not support interactive user confirmation");

		assertThat(this.requests).containsExactly("GET /api/channel/UC123/");
	}

	@Test
	void playlistDeleteRefusedWhenUserDeclines() throws IOException {
		startServer();
		McpSyncRequestContext context = elicitationContext(
				new StructuredElicitResult<>(ElicitResult.Action.DECLINE, null, null));

		assertThatThrownBy(() -> playlistTools().deletePlaylist(context, "PL123", false))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("user did not confirm");

		assertThat(this.requests).containsExactly("GET /api/playlist/PL123/");
	}

	@Test
	void playlistDeleteWithVideosPassesFlag() throws IOException {
		startServer();
		McpSyncRequestContext context = confirmedContext();

		DeletePlaylistResult result = playlistTools().deletePlaylist(context, "PL123", true);

		assertThat(result.deleted()).isTrue();
		assertThat(result.playlistId()).isEqualTo("PL123");
		assertThat(result.playlistName()).isEqualTo("My List");
		assertThat(result.deleteVideos()).isTrue();
		assertThat(this.requests).containsExactly("GET /api/playlist/PL123/",
				"DELETE /api/playlist/PL123/?delete_videos=true");
	}

	@Test
	void playlistDeleteWithoutFlagKeepsVideos() throws IOException {
		startServer();
		McpSyncRequestContext context = confirmedContext();

		DeletePlaylistResult result = playlistTools().deletePlaylist(context, "PL123", null);

		assertThat(result.deleted()).isTrue();
		assertThat(result.deleteVideos()).isFalse();
		assertThat(this.requests).containsExactly("GET /api/playlist/PL123/", "DELETE /api/playlist/PL123/");
	}

	private McpSyncRequestContext confirmedContext() {
		return elicitationContext(new StructuredElicitResult<>(
				ElicitResult.Action.ACCEPT, new UserConfirmation.Confirmation(true), null));
	}

	@SuppressWarnings("unchecked")
	private McpSyncRequestContext elicitationContext(
			StructuredElicitResult<UserConfirmation.Confirmation> result) {
		McpSyncRequestContext context = mock(McpSyncRequestContext.class);
		when(context.elicitEnabled()).thenReturn(true);
		when(context.elicit(any(Consumer.class), eq(UserConfirmation.Confirmation.class))).thenReturn(result);
		return context;
	}

	private ChannelTools channelTools() {
		return new ChannelTools(client());
	}

	private PlaylistTools playlistTools() {
		return new PlaylistTools(client());
	}

	private TubeArchivistClient client() {
		TubeArchivistProperties properties = new TubeArchivistProperties(
				"http://127.0.0.1:" + this.server.getAddress().getPort(), "token", Duration.ofSeconds(2),
				Duration.ofSeconds(2));
		return new TubeArchivistClient(properties, JsonMapper.builder().build());
	}

	private void startServer() throws IOException {
		this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		this.server.createContext("/", (exchange) -> {
			String method = exchange.getRequestMethod();
			String path = exchange.getRequestURI().toString();
			this.requests.add(method + " " + path);
			if ("GET".equals(method)) {
				String body = path.startsWith("/api/channel/") ? CHANNEL : PLAYLIST;
				byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
				exchange.getResponseHeaders().add("Content-Type", "application/json");
				exchange.sendResponseHeaders(200, bytes.length);
				try (OutputStream out = exchange.getResponseBody()) {
					out.write(bytes);
				}
			}
			else {
				exchange.sendResponseHeaders(204, -1);
			}
			exchange.close();
		});
		this.server.start();
	}

}
