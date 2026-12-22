package stream.happyhobo.tubearchivistmcp.tools;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import com.sun.net.httpserver.HttpServer;
import io.modelcontextprotocol.spec.McpSchema.ElicitResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.ai.mcp.annotation.context.StructuredElicitResult;

import stream.happyhobo.tubearchivistmcp.client.TubeArchivistClient;
import stream.happyhobo.tubearchivistmcp.config.TubeArchivistProperties;
import stream.happyhobo.tubearchivistmcp.model.DeleteVideoResult;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class VideoToolsTests {

	private final AtomicInteger requestCount = new AtomicInteger();

	private final AtomicReference<String> method = new AtomicReference<>();

	private final AtomicReference<String> rawUri = new AtomicReference<>();

	private HttpServer server;

	@AfterEach
	void stopServer() {
		if (this.server != null) {
			this.server.stop(0);
		}
	}

	@Test
	void deleteRefusedWhenClientCannotElicit() throws IOException {
		startServer();
		McpSyncRequestContext context = mock(McpSyncRequestContext.class);
		when(context.elicitEnabled()).thenReturn(false);

		assertThatThrownBy(() -> newTools().deleteVideo(context, "dQw4w9WgXcQ", null))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("does not support interactive user confirmation");

		assertThat(this.requestCount.get()).isZero();
	}

	@Test
	void deleteRefusedWhenUserDeclines() throws IOException {
		startServer();
		McpSyncRequestContext context = elicitationContext(
				new StructuredElicitResult<>(ElicitResult.Action.DECLINE, null, null));

		assertThatThrownBy(() -> newTools().deleteVideo(context, "dQw4w9WgXcQ", null))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("user did not confirm");

		assertThat(this.requestCount.get()).isZero();
	}

	@Test
	void deleteRefusedWhenConfirmationCheckboxNotChecked() throws IOException {
		startServer();
		McpSyncRequestContext context = elicitationContext(new StructuredElicitResult<>(
				ElicitResult.Action.ACCEPT, new UserConfirmation.Confirmation(false), null));

		assertThatThrownBy(() -> newTools().deleteVideo(context, "dQw4w9WgXcQ", null))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("user did not confirm");

		assertThat(this.requestCount.get()).isZero();
	}

	@Test
	void deletesVideoOnlyAfterConfirmation() throws IOException {
		startServer();
		McpSyncRequestContext context = elicitationContext(new StructuredElicitResult<>(
				ElicitResult.Action.ACCEPT, new UserConfirmation.Confirmation(true), null));

		DeleteVideoResult result = newTools().deleteVideo(context, "dQw4w9WgXcQ", true);

		assertThat(result.deleted()).isTrue();
		assertThat(result.videoId()).isEqualTo("dQw4w9WgXcQ");
		assertThat(result.ignored()).isTrue();
		assertThat(this.requestCount.get()).isEqualTo(1);
		assertThat(this.method.get()).isEqualTo("DELETE");
		assertThat(this.rawUri.get()).isEqualTo("/api/video/dQw4w9WgXcQ/?ignore=true");
	}

	@Test
	void invalidVideoIdIsRejectedBeforeConfirmation() {
		McpSyncRequestContext context = mock(McpSyncRequestContext.class);

		assertThatThrownBy(() -> newTools().deleteVideo(context, "../secret", null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("videoId");

		verifyNoInteractions(context);
	}

	@SuppressWarnings("unchecked")
	private McpSyncRequestContext elicitationContext(
			StructuredElicitResult<UserConfirmation.Confirmation> result) {
		McpSyncRequestContext context = mock(McpSyncRequestContext.class);
		when(context.elicitEnabled()).thenReturn(true);
		when(context.elicit(any(Consumer.class), eq(UserConfirmation.Confirmation.class))).thenReturn(result);
		return context;
	}

	private VideoTools newTools() {
		TubeArchivistProperties properties = new TubeArchivistProperties(
				(this.server != null) ? "http://127.0.0.1:" + this.server.getAddress().getPort()
						: "http://127.0.0.1:1",
				"token", Duration.ofSeconds(2), Duration.ofSeconds(2));
		return new VideoTools(new TubeArchivistClient(properties, JsonMapper.builder().build()));
	}

	private void startServer() throws IOException {
		this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		this.server.createContext("/", (exchange) -> {
			this.requestCount.incrementAndGet();
			this.method.set(exchange.getRequestMethod());
			this.rawUri.set(exchange.getRequestURI().toString());
			exchange.sendResponseHeaders(204, -1);
			exchange.close();
		});
		this.server.start();
	}

}
