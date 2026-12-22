package stream.happyhobo.tubearchivistmcp.client;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import stream.happyhobo.tubearchivistmcp.api.ApiPing;
import stream.happyhobo.tubearchivistmcp.api.ApiSearchResponse;
import stream.happyhobo.tubearchivistmcp.api.ApiVideo;
import stream.happyhobo.tubearchivistmcp.config.TubeArchivistProperties;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TubeArchivistClientTests {

	private HttpServer server;

	@AfterEach
	void stopServer() {
		if (this.server != null) {
			this.server.stop(0);
		}
	}

	@Test
	void sendsTokenHeaderAndDeserializesDto() throws IOException {
		AtomicReference<String> authorization = new AtomicReference<>();
		startServer(200, "application/json",
				"{\"response\":\"pong\",\"user\":3,\"version\":\"0.6.2\"}", authorization);
		TubeArchivistClient client = newClient("test-token");

		ApiPing response = client.get("/api/ping/", Map.of(), ApiPing.class);

		assertThat(response.response()).isEqualTo("pong");
		assertThat(response.user()).isEqualTo(3);
		assertThat(response.version()).isEqualTo("0.6.2");
		assertThat(authorization.get()).isEqualTo("Token test-token");
	}

	@Test
	void readsPlainTextHealthBody() throws IOException {
		startServer(200, "text/plain", "OK", new AtomicReference<>());
		TubeArchivistClient client = newClient("test-token");

		String response = client.get("/api/health/", Map.of(), String.class);

		assertThat(response).isEqualTo("OK");
	}

	@Test
	void mapsErrorStatusAndDetailToException() throws IOException {
		startServer(403, "application/json", "{\"detail\":\"Authentication credentials were not provided.\"}",
				new AtomicReference<>());
		TubeArchivistClient client = newClient("test-token");

		assertThatThrownBy(() -> client.get("/api/ping/", Map.of(), ApiPing.class))
			.isInstanceOf(TubeArchivistException.class)
			.hasMessage("TubeArchivist returned HTTP 403: Authentication credentials were not provided.")
			.satisfies(ex -> assertThat(((TubeArchivistException) ex).getStatusCode()).isEqualTo(403));
	}

	@Test
	void encodesQueryValues() throws IOException {
		AtomicReference<String> rawQuery = new AtomicReference<>();
		this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		this.server.createContext("/api/search/", exchange -> {
			rawQuery.set(exchange.getRequestURI().getRawQuery());
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(200, 2);
			try (OutputStream out = exchange.getResponseBody()) {
				out.write("{}".getBytes(StandardCharsets.UTF_8));
			}
		});
		this.server.start();
		TubeArchivistClient client = newClient("test-token");

		client.get("/api/search/", Map.of("query", "spring boot tutorial"), ApiSearchResponse.class);

		assertThat(rawQuery.get()).isEqualTo("query=spring%20boot%20tutorial");
	}

	@Test
	void deserializesNestedSnakeCaseVideoDtoAndIgnoresUnknownFields() throws IOException {
		startServer(200, "application/json", """
				{
				  "youtube_id": "dQw4w9WgXcQ",
				  "title": "Test Video",
				  "channel": { "channel_id": "UC123", "channel_name": "Test Channel" },
				  "player": { "watched": true, "duration": 600, "duration_str": "10:00", "progress": 42.5 },
				  "stats": { "view_count": 1000, "like_count": 50, "dislike_count": 2, "average_rating": 5.0 },
				  "chapters": [ { "startTime": 0, "endTime": 15, "text": "Intro" } ],
				  "some_new_field": "ignored"
				}
				""", new AtomicReference<>());
		TubeArchivistClient client = newClient("test-token");

		ApiVideo video = client.get("/api/video/{videoId}/", Map.of(), ApiVideo.class, "dQw4w9WgXcQ");

		assertThat(video.youtubeId()).isEqualTo("dQw4w9WgXcQ");
		assertThat(video.channel().channelId()).isEqualTo("UC123");
		assertThat(video.player().duration()).isEqualTo(600);
		assertThat(video.stats().viewCount()).isEqualTo(1000L);
		assertThat(video.chapters()).hasSize(1);
		assertThat(video.chapters().get(0).text()).isEqualTo("Intro");
	}

	private void startServer(int status, String contentType, String body,
			AtomicReference<String> authorization) throws IOException {
		this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		this.server.createContext("/", exchange -> {
			authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
			byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", contentType);
			exchange.sendResponseHeaders(status, bytes.length);
			try (OutputStream out = exchange.getResponseBody()) {
				out.write(bytes);
			}
		});
		this.server.start();
	}

	private TubeArchivistClient newClient(String token) {
		TubeArchivistProperties properties = new TubeArchivistProperties(
				"http://127.0.0.1:" + this.server.getAddress().getPort() + "/", token, Duration.ofSeconds(2),
				Duration.ofSeconds(2));
		return new TubeArchivistClient(properties, JsonMapper.builder().build());
	}

}
