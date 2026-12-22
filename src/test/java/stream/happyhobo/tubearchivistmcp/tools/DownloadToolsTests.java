package stream.happyhobo.tubearchivistmcp.tools;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import stream.happyhobo.tubearchivistmcp.api.ApiAddDownloadRequest;
import stream.happyhobo.tubearchivistmcp.api.ApiDownloadUpdate;
import stream.happyhobo.tubearchivistmcp.client.TubeArchivistClient;
import stream.happyhobo.tubearchivistmcp.config.TubeArchivistProperties;
import stream.happyhobo.tubearchivistmcp.model.AsyncTaskResult;
import stream.happyhobo.tubearchivistmcp.model.DeleteDownloadResult;
import stream.happyhobo.tubearchivistmcp.model.DownloadQueueItem;
import stream.happyhobo.tubearchivistmcp.model.DownloadUpdateResult;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DownloadToolsTests {

	private final JsonMapper jsonMapper = JsonMapper.builder().build();

	private final AtomicReference<String> method = new AtomicReference<>();

	private final AtomicReference<String> rawUri = new AtomicReference<>();

	private final AtomicReference<String> requestBody = new AtomicReference<>();

	private HttpServer server;

	@AfterEach
	void stopServer() {
		if (this.server != null) {
			this.server.stop(0);
		}
	}

	@Test
	void addsDownloadsWithFlagsAndPendingItems() throws IOException {
		startServer(200, "{\"message\":\"add to queue task started\",\"task_id\":\"task-1\"}");

		AsyncTaskResult result = newTools().addDownloads(List.of("dQw4w9WgXcQ", "https://youtu.be/abc12345678"), true,
				false, true);

		assertThat(result.taskId()).isEqualTo("task-1");
		assertThat(result.message()).isEqualTo("add to queue task started");
		assertThat(this.method.get()).isEqualTo("POST");
		assertThat(this.rawUri.get()).isEqualTo("/api/download/?autostart=true&flat=false&force=true");
		ApiAddDownloadRequest sent = this.jsonMapper.readValue(this.requestBody.get(), ApiAddDownloadRequest.class);
		assertThat(sent.data()).hasSize(2);
		assertThat(sent.data().get(0).youtubeId()).isEqualTo("dQw4w9WgXcQ");
		assertThat(sent.data().get(0).status()).isEqualTo("pending");
		assertThat(sent.data().get(1).youtubeId())
			.isEqualTo("https://youtu.be/abc12345678");
	}

	@Test
	void defaultsAutostartToTrue() throws IOException {
		startServer(200, "{\"message\":\"add to queue task started\",\"task_id\":\"task-1\"}");

		newTools().addDownloads(List.of("dQw4w9WgXcQ"), null, null, null);

		assertThat(this.method.get()).isEqualTo("POST");
		assertThat(this.rawUri.get()).isEqualTo("/api/download/?autostart=true");
	}

	@Test
	void listDownloadsSendsFiltersAsQueryParams() throws IOException {
		startServer(200, "{\"data\":[],\"paginate\":null}");

		var result = newTools().listDownloads("UC123", true, "PENDING", 2, "spring boot", "videos");

		assertThat(result.items()).isEmpty();
		assertThat(result.pagination()).isNull();
		assertThat(this.method.get()).isEqualTo("GET");
		assertThat(this.rawUri.get()).isEqualTo(
				"/api/download/?channel=UC123&error=true&filter=pending&page=2&q=spring%20boot&vid_type=videos");
	}

	@Test
	void getsOneDownloadItem() throws IOException {
		startServer(200, "{\"status\":\"pending\"}");

		DownloadQueueItem result = newTools().getDownload("dQw4w9WgXcQ");

		assertThat(result.status()).isEqualTo("pending");
		assertThat(this.method.get()).isEqualTo("GET");
		assertThat(this.rawUri.get()).isEqualTo("/api/download/dQw4w9WgXcQ/");
	}

	@Test
	void updatesDownloadItemStatus() throws IOException {
		startServer(200, "{\"status\":\"priority\"}");

		DownloadUpdateResult result = newTools().updateDownloadItem("dQw4w9WgXcQ", "PRIORITY");

		assertThat(result.videoId()).isEqualTo("dQw4w9WgXcQ");
		assertThat(result.status()).isEqualTo("priority");
		assertThat(this.method.get()).isEqualTo("POST");
		assertThat(this.rawUri.get()).isEqualTo("/api/download/dQw4w9WgXcQ/");
		ApiDownloadUpdate sent = this.jsonMapper.readValue(this.requestBody.get(), ApiDownloadUpdate.class);
		assertThat(sent.status()).isEqualTo("priority");
	}

	@Test
	void deletesDownloadItem() throws IOException {
		startServer(204, "");

		DeleteDownloadResult result = newTools().deleteDownloadItem("dQw4w9WgXcQ");

		assertThat(result.deleted()).isTrue();
		assertThat(result.videoId()).isEqualTo("dQw4w9WgXcQ");
		assertThat(this.method.get()).isEqualTo("DELETE");
		assertThat(this.rawUri.get()).isEqualTo("/api/download/dQw4w9WgXcQ/");
	}

	@Test
	void validatesInputs() {
		DownloadTools tools = new DownloadTools(new TubeArchivistClient(
				new TubeArchivistProperties("http://127.0.0.1:1", "token", Duration.ofSeconds(1),
						Duration.ofSeconds(1)),
				this.jsonMapper));

		assertThatThrownBy(() -> tools.addDownloads(List.of(), null, null, null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("youtubeIds");
		assertThatThrownBy(() -> tools.addDownloads(List.of(" "), null, null, null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("blank");
		assertThatThrownBy(() -> tools.listDownloads(null, null, "invalid", null, null, null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("filter");
		assertThatThrownBy(() -> tools.listDownloads(null, null, null, 0, null, null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("page");
		assertThatThrownBy(() -> tools.listDownloads(null, null, null, null, null, "invalid"))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("vidType");
		assertThatThrownBy(() -> tools.updateDownloadItem("dQw4w9WgXcQ", "delete"))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("status");
		assertThatThrownBy(() -> tools.getDownload("../secret"))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("videoId");
	}

	private DownloadTools newTools() {
		TubeArchivistProperties properties = new TubeArchivistProperties(
				"http://127.0.0.1:" + this.server.getAddress().getPort(), "token", Duration.ofSeconds(2),
				Duration.ofSeconds(2));
		return new DownloadTools(new TubeArchivistClient(properties, this.jsonMapper));
	}

	private void startServer(int status, String body) throws IOException {
		this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		this.server.createContext("/", exchange -> {
			this.method.set(exchange.getRequestMethod());
			this.rawUri.set(exchange.getRequestURI().toString());
			this.requestBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
			byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			if (status == 204) {
				exchange.sendResponseHeaders(status, -1);
			}
			else {
				exchange.sendResponseHeaders(status, bytes.length);
				try (OutputStream out = exchange.getResponseBody()) {
					out.write(bytes);
				}
			}
			exchange.close();
		});
		this.server.start();
	}

}
