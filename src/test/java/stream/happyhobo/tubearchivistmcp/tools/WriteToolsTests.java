package stream.happyhobo.tubearchivistmcp.tools;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import stream.happyhobo.tubearchivistmcp.api.ApiChannelSubscriptionRequest;
import stream.happyhobo.tubearchivistmcp.api.ApiChannelUpdate;
import stream.happyhobo.tubearchivistmcp.api.ApiCustomPlaylistCreateRequest;
import stream.happyhobo.tubearchivistmcp.api.ApiPlaylistCustomModifyRequest;
import stream.happyhobo.tubearchivistmcp.api.ApiPlaylistSubscriptionRequest;
import stream.happyhobo.tubearchivistmcp.api.ApiPlaylistUpdateRequest;
import stream.happyhobo.tubearchivistmcp.api.ApiRefreshRequest;
import stream.happyhobo.tubearchivistmcp.api.ApiScheduleRequest;
import stream.happyhobo.tubearchivistmcp.api.ApiTaskControlRequest;
import stream.happyhobo.tubearchivistmcp.api.ApiWatchedChange;
import stream.happyhobo.tubearchivistmcp.client.TubeArchivistClient;
import stream.happyhobo.tubearchivistmcp.config.TubeArchivistProperties;
import stream.happyhobo.tubearchivistmcp.model.AsyncTaskResult;
import stream.happyhobo.tubearchivistmcp.model.ChannelDetail;
import stream.happyhobo.tubearchivistmcp.model.ChannelSubscriptionResult;
import stream.happyhobo.tubearchivistmcp.model.PlaylistDetail;
import stream.happyhobo.tubearchivistmcp.model.Schedule;
import stream.happyhobo.tubearchivistmcp.model.WatchedStateResult;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WriteToolsTests {

	private static final String CHANNEL = """
			{
			  "channel_id": "UC123", "channel_name": "Test Channel", "channel_active": true,
			  "channel_subscribed": false, "channel_subs": 1234, "channel_description": "desc"
			}
			""";

	private static final String PLAYLIST = """
			{
			  "playlist_id": "PL123", "playlist_name": "My List", "playlist_channel": "Test Channel",
			  "playlist_channel_id": "UC123", "playlist_active": true, "playlist_subscribed": false,
			  "playlist_type": "custom", "playlist_sort_order": "bottom", "playlist_thumbnail": "/thumb.jpg",
			  "playlist_entries": [
			    { "youtube_id": "dQw4w9WgXcQ", "title": "Test Video", "uploader": "U", "idx": 0, "downloaded": true }
			  ]
			}
			""";

	private static final String TASK =
			"{ \"message\": \"task started\", \"task_id\": \"task-1\" }";

	private static final String SCHEDULE = """
			{
			  "name": "download_pending", "schedule": "0 0 * * *", "schedule_human": "daily",
			  "last_run_at": "2024-01-02T00:00:00Z", "config": { "days": 90 }
			}
			""";

	private final JsonMapper jsonMapper = JsonMapper.builder().build();

	private final List<String> requests = new CopyOnWriteArrayList<>();

	private final List<String> requestBodies = new CopyOnWriteArrayList<>();

	private final AtomicReference<String> lastBody = new AtomicReference<>();

	private HttpServer server;

	@AfterEach
	void stopServer() {
		if (this.server != null) {
			this.server.stop(0);
		}
	}

	@Test
	void subscribeChannelsPostsExpectedBody() throws IOException {
		startServer();

		ChannelSubscriptionResult result = channelTools().subscribeChannels(List.of("UC123", "UC456"), null);

		assertThat(result.subscribed()).isTrue();
		assertThat(result.channelIds()).containsExactly("UC123", "UC456");
		assertThat(this.requests).containsExactly("POST /api/channel/");
		ApiChannelSubscriptionRequest sent = this.jsonMapper.readValue(this.lastBody.get(),
				ApiChannelSubscriptionRequest.class);
		assertThat(sent.data()).hasSize(2);
		assertThat(sent.data().get(0).channelId()).isEqualTo("UC123");
		assertThat(sent.data().get(0).channelSubscribed()).isTrue();
	}

	@Test
	void updateChannelPostsOnlyProvidedFieldsAndReturnsDetail() throws IOException {
		startServer();

		ChannelDetail detail = channelTools().updateChannel("UC123", false, "mp4", 30, null, null, null, null,
				null);

		assertThat(this.requests).containsExactly("POST /api/channel/UC123/", "GET /api/channel/UC123/");
		assertThat(this.requestBodies.get(1)).isEmpty();
		ApiChannelUpdate sent = this.jsonMapper.readValue(this.requestBodies.get(0), ApiChannelUpdate.class);
		assertThat(sent.channelSubscribed()).isFalse();
		assertThat(sent.channelOverwrites().downloadFormat()).isEqualTo("mp4");
		assertThat(sent.channelOverwrites().autodeleteDays()).isEqualTo(30);
		assertThat(this.requestBodies.get(0)).doesNotContain("index_playlists");
		assertThat(detail.channelId()).isEqualTo("UC123");
		assertThat(detail.subscribed()).isFalse();
	}

	@Test
	void subscribeAndUpdatePlaylistsPostExpectedBodies() throws IOException {
		startServer();
		PlaylistTools tools = playlistTools();

		AsyncTaskResult subscribed = tools.subscribePlaylists(List.of("PL123", "PL456"));

		assertThat(subscribed.taskId()).isEqualTo("task-1");
		ApiPlaylistSubscriptionRequest subscription = this.jsonMapper.readValue(this.lastBody.get(),
				ApiPlaylistSubscriptionRequest.class);
		assertThat(subscription.data()).hasSize(2);
		assertThat(subscription.data().get(0).playlistId()).isEqualTo("PL123");
		assertThat(subscription.data().get(0).playlistSubscribed()).isTrue();

		PlaylistDetail updated = tools.updatePlaylist("PL123", false, "bottom");

		assertThat(updated.playlistId()).isEqualTo("PL123");
		assertThat(updated.sortOrder()).isEqualTo("bottom");
		ApiPlaylistUpdateRequest update = this.jsonMapper.readValue(this.lastBody.get(),
				ApiPlaylistUpdateRequest.class);
		assertThat(update.playlistSubscribed()).isFalse();
		assertThat(update.playlistSortOrder()).isEqualTo("bottom");
		assertThat(this.requests).containsExactly("POST /api/playlist/", "POST /api/playlist/PL123/");
	}

	@Test
	void createAndModifyCustomPlaylist() throws IOException {
		startServer();
		PlaylistTools tools = playlistTools();

		PlaylistDetail created = tools.createCustomPlaylist("My List");

		assertThat(created.playlistId()).isEqualTo("PL123");
		ApiCustomPlaylistCreateRequest create = this.jsonMapper.readValue(this.lastBody.get(),
				ApiCustomPlaylistCreateRequest.class);
		assertThat(create.playlistName()).isEqualTo("My List");

		PlaylistDetail modified = tools.modifyCustomPlaylist("PL123", "up", "dQw4w9WgXcQ");

		assertThat(modified.entries()).hasSize(1);
		ApiPlaylistCustomModifyRequest modify = this.jsonMapper.readValue(this.lastBody.get(),
				ApiPlaylistCustomModifyRequest.class);
		assertThat(modify.action()).isEqualTo("up");
		assertThat(modify.videoId()).isEqualTo("dQw4w9WgXcQ");
		assertThat(this.requests).containsExactly("POST /api/playlist/custom/",
				"POST /api/playlist/custom/PL123/");
	}

	@Test
	void setWatchedPostsExpectedBody() throws IOException {
		startServer();

		WatchedStateResult result = videoTools().setWatched("dQw4w9WgXcQ", true);

		assertThat(result.videoId()).isEqualTo("dQw4w9WgXcQ");
		assertThat(result.watched()).isTrue();
		assertThat(this.requests).containsExactly("POST /api/watched/");
		ApiWatchedChange sent = this.jsonMapper.readValue(this.lastBody.get(), ApiWatchedChange.class);
		assertThat(sent.id()).isEqualTo("dQw4w9WgXcQ");
		assertThat(sent.isWatched()).isTrue();
	}

	@Test
	void refreshAndTaskActionsHitCorrectPaths() throws IOException {
		startServer();
		TaskTools tools = taskTools();

		AsyncTaskResult refreshed = tools.refresh(List.of("dQw4w9WgXcQ"), null, List.of("PL123"), true);

		assertThat(refreshed.taskId()).isEqualTo("task-1");
		assertThat(this.requests).containsExactly("POST /api/refresh/?extract_videos=true");
		ApiRefreshRequest refresh = this.jsonMapper.readValue(this.lastBody.get(), ApiRefreshRequest.class);
		assertThat(refresh.video()).containsExactly("dQw4w9WgXcQ");
		assertThat(refresh.channel()).isNull();
		assertThat(refresh.playlist()).containsExactly("PL123");

		AsyncTaskResult ran = tools.runTask("download_pending");
		assertThat(ran.taskId()).isEqualTo("task-1");

		var controlled = tools.controlTask("t1", "STOP");
		assertThat(controlled.submitted()).isTrue();
		assertThat(controlled.command()).isEqualTo("stop");
		ApiTaskControlRequest command = this.jsonMapper.readValue(this.lastBody.get(),
				ApiTaskControlRequest.class);
		assertThat(command.command()).isEqualTo("stop");

		Schedule saved = tools.upsertSchedule("download_pending", "0 0 * * *", Map.of("days", 90));
		assertThat(saved.name()).isEqualTo("download_pending");
		ApiScheduleRequest schedule = this.jsonMapper.readValue(this.lastBody.get(), ApiScheduleRequest.class);
		assertThat(schedule.schedule()).isEqualTo("0 0 * * *");
		assertThat(schedule.config()).containsEntry("days", 90);

		var deleted = tools.deleteSchedule("download_pending");
		assertThat(deleted.deleted()).isTrue();
		assertThat(deleted.taskName()).isEqualTo("download_pending");
		assertThat(this.requests).containsExactly("POST /api/refresh/?extract_videos=true",
				"POST /api/task/by-name/download_pending/", "POST /api/task/by-id/t1/",
				"POST /api/task/schedule/download_pending/", "DELETE /api/task/schedule/download_pending/");
	}

	@Test
	void validatesWriteInputsBeforeCallingHttp() {
		VideoTools videoTools = videoToolsUnreachable();
		assertThatThrownBy(() -> videoTools.setWatched("bad id", true))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("id");
		assertThatThrownBy(() -> videoTools.setWatched("dQw4w9WgXcQ", null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("watched");

		ChannelTools channelTools = channelToolsUnreachable();
		assertThatThrownBy(() -> channelTools.subscribeChannels(List.of(), null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("channelIds");
		assertThatThrownBy(() -> channelTools.subscribeChannels(List.of("bad id"), null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("channelId");
		assertThatThrownBy(() -> channelTools.updateChannel("UC123", null, null, null, null, null, null, null,
				null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("at least one");

		PlaylistTools playlistTools = playlistToolsUnreachable();
		assertThatThrownBy(() -> playlistTools.subscribePlaylists(null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("playlistIds");
		assertThatThrownBy(() -> playlistTools.updatePlaylist("PL123", null, "middle"))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("sortOrder");
		assertThatThrownBy(() -> playlistTools.updatePlaylist("PL123", null, null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("subscribed");
		assertThatThrownBy(() -> playlistTools.createCustomPlaylist(" "))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("playlistName");
		assertThatThrownBy(() -> playlistTools.modifyCustomPlaylist("PL123", "bad", "dQw4w9WgXcQ"))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("action");
		assertThatThrownBy(() -> playlistTools.modifyCustomPlaylist("PL123", "up", "bad id"))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("videoId");

		TaskTools taskTools = taskToolsUnreachable();
		assertThatThrownBy(() -> taskTools.refresh(null, null, null, null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("provide at least one");
		assertThatThrownBy(() -> taskTools.refresh(List.of("bad id"), null, null, null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("videoIds");
		assertThatThrownBy(() -> taskTools.runTask("../x"))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("taskName");
		assertThatThrownBy(() -> taskTools.controlTask("t1", "bad"))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("command");
		assertThatThrownBy(() -> taskTools.upsertSchedule("download_pending", " ", null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("schedule");
		assertThatThrownBy(() -> taskTools.deleteSchedule("../x"))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("taskName");
	}

	private void startServer() throws IOException {
		this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		this.server.createContext("/", (exchange) -> {
			String method = exchange.getRequestMethod();
			String path = exchange.getRequestURI().getPath();
			String query = exchange.getRequestURI().getRawQuery();
			String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
			this.lastBody.set(body);
			this.requestBodies.add(body);
			this.requests.add(method + " " + path + ((query != null) ? "?" + query : ""));
			String response = "{}";
			int status = 200;
			switch (method + " " + path) {
				case "POST /api/channel/" -> response = body;
				case "POST /api/channel/UC123/" -> response = "{\"channel_subscribed\":false}";
				case "GET /api/channel/UC123/" -> response = CHANNEL;
				case "POST /api/playlist/", "POST /api/refresh/",
						"POST /api/task/by-name/download_pending/" -> response = TASK;
				case "POST /api/playlist/PL123/", "POST /api/playlist/custom/",
						"POST /api/playlist/custom/PL123/" -> response = PLAYLIST;
				case "POST /api/watched/" -> response = body;
				case "POST /api/task/schedule/download_pending/" -> response = SCHEDULE;
				case "POST /api/task/by-id/t1/", "DELETE /api/task/schedule/download_pending/" -> status = 204;
				default -> {
				}
			}
			if (status == 204) {
				exchange.sendResponseHeaders(status, -1);
			}
			else {
				byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
				exchange.getResponseHeaders().add("Content-Type", "application/json");
				exchange.sendResponseHeaders(status, bytes.length);
				try (OutputStream out = exchange.getResponseBody()) {
					out.write(bytes);
				}
			}
			exchange.close();
		});
		this.server.start();
	}

	private TubeArchivistClient client() {
		TubeArchivistProperties properties = new TubeArchivistProperties(
				"http://127.0.0.1:" + this.server.getAddress().getPort(), "token", Duration.ofSeconds(2),
				Duration.ofSeconds(2));
		return new TubeArchivistClient(properties, this.jsonMapper);
	}

	private TubeArchivistClient unreachableClient() {
		return new TubeArchivistClient(new TubeArchivistProperties("http://127.0.0.1:1", "token",
				Duration.ofSeconds(1), Duration.ofSeconds(1)), this.jsonMapper);
	}

	private ChannelTools channelTools() {
		return new ChannelTools(client());
	}

	private ChannelTools channelToolsUnreachable() {
		return new ChannelTools(unreachableClient());
	}

	private PlaylistTools playlistTools() {
		return new PlaylistTools(client());
	}

	private PlaylistTools playlistToolsUnreachable() {
		return new PlaylistTools(unreachableClient());
	}

	private VideoTools videoTools() {
		return new VideoTools(client());
	}

	private VideoTools videoToolsUnreachable() {
		return new VideoTools(unreachableClient());
	}

	private TaskTools taskTools() {
		return new TaskTools(client());
	}

	private TaskTools taskToolsUnreachable() {
		return new TaskTools(unreachableClient());
	}

}
