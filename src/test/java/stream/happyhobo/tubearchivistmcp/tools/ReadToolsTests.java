package stream.happyhobo.tubearchivistmcp.tools;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import stream.happyhobo.tubearchivistmcp.client.TubeArchivistClient;
import stream.happyhobo.tubearchivistmcp.config.TubeArchivistProperties;
import stream.happyhobo.tubearchivistmcp.model.ChannelDetail;
import stream.happyhobo.tubearchivistmcp.model.ChannelListResponse;
import stream.happyhobo.tubearchivistmcp.model.Notification;
import stream.happyhobo.tubearchivistmcp.model.PlaylistDetail;
import stream.happyhobo.tubearchivistmcp.model.PlaylistListResponse;
import stream.happyhobo.tubearchivistmcp.model.Schedule;
import stream.happyhobo.tubearchivistmcp.model.StatsResponse;
import stream.happyhobo.tubearchivistmcp.model.TaskResult;
import stream.happyhobo.tubearchivistmcp.model.VideoComment;
import stream.happyhobo.tubearchivistmcp.model.VideoListResponse;
import stream.happyhobo.tubearchivistmcp.model.VideoSummary;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReadToolsTests {

	private static final String VIDEO_LIST = """
			{
			  "data": [
			    {
			      "youtube_id": "dQw4w9WgXcQ", "title": "Test Video",
			      "channel": { "channel_id": "UC123", "channel_name": "Test Channel" },
			      "published": "2024-01-02", "vid_type": "videos",
			      "player": { "watched": true, "duration": 600, "duration_str": "10:00" },
			      "stats": { "view_count": 1000 }
			    }
			  ],
			  "paginate": {
			    "page_size": 25, "page_from": 0, "prev_pages": null, "current_page": 2,
			    "max_hits": false, "params": "", "last_page": 3, "next_pages": [3], "total_hits": 50
			  }
			}
			""";

	private static final String COMMENTS = """
			[
			  {
			    "comment_id": "c1", "comment_author": "Alice", "comment_author_id": "UCa",
			    "comment_author_is_uploader": false, "comment_text": "hello", "comment_likecount": 5,
			    "comment_parent": "root", "comment_time_text": "1 day ago", "comment_timestamp": 1700000000,
			    "comment_replies": [
			      { "comment_id": "c2", "comment_author": "Bob", "comment_text": "reply", "comment_parent": "c1" }
			    ]
			  }
			]
			""";

	private static final String SIMILAR = """
			[
			  {
			    "youtube_id": "dQw4w9WgXcQ", "title": "Test Video",
			    "channel": { "channel_id": "UC123", "channel_name": "Test Channel" },
			    "published": "2024-01-02", "vid_type": "videos",
			    "player": { "watched": false, "duration": 600, "duration_str": "10:00" },
			    "stats": { "view_count": 1000 }
			  }
			]
			""";

	private static final String CHANNEL_LIST = """
			{
			  "data": [
			    { "channel_id": "UC123", "channel_name": "Test Channel", "channel_active": true,
			      "channel_subscribed": true, "channel_subs": 1234, "channel_description": "desc" }
			  ],
			  "paginate": { "page_size": 25, "page_from": 0, "prev_pages": null, "current_page": 1,
			    "max_hits": false, "params": "", "last_page": 1, "next_pages": null, "total_hits": 1 }
			}
			""";

	private static final String CHANNEL = """
			{
			  "channel_id": "UC123", "channel_name": "Test Channel", "channel_active": true,
			  "channel_subscribed": true, "channel_subs": 1234, "channel_description": "desc",
			  "channel_tags": ["tech"], "channel_tabs": ["videos"],
			  "channel_overwrites": { "download_format": "mp4" }
			}
			""";

	private static final String PLAYLIST_LIST = """
			{
			  "data": [
			    { "playlist_id": "PL123", "playlist_name": "My List", "playlist_channel": "Test Channel",
			      "playlist_channel_id": "UC123", "playlist_active": true, "playlist_subscribed": false,
			      "playlist_type": "custom", "playlist_entries": [ { "youtube_id": "a" } ] }
			  ],
			  "paginate": { "page_size": 25, "page_from": 0, "prev_pages": null, "current_page": 1,
			    "max_hits": false, "params": "", "last_page": 1, "next_pages": null, "total_hits": 1 }
			}
			""";

	private static final String PLAYLIST = """
			{
			  "playlist_id": "PL123", "playlist_name": "My List", "playlist_channel": "Test Channel",
			  "playlist_channel_id": "UC123", "playlist_active": true, "playlist_subscribed": false,
			  "playlist_type": "custom", "playlist_sort_order": "top", "playlist_thumbnail": "/thumb.jpg",
			  "playlist_entries": [
			    { "youtube_id": "a", "title": "A", "uploader": "U", "idx": 0, "downloaded": true }
			  ]
			}
			""";

	private static final String TASKS = """
			[
			  {
			    "task_id": "t1", "name": "download_pending", "status": "SUCCESS", "result": "ok",
			    "date_done": "2024-01-02T00:00:00", "args": ["x"], "kwargs": { "a": 1 },
			    "children": ["c"], "worker": "w", "retries": 0, "queue": "q", "traceback": null
			  }
			]
			""";

	private static final String SCHEDULE = """
			{
			  "name": "download_pending", "schedule": "0 0 * * *", "schedule_human": "daily",
			  "last_run_at": "2024-01-02T00:00:00Z", "config": { "days": 90 }
			}
			""";

	private static final String NOTIFICATIONS = """
			[
			  {
			    "id": "n1", "title": "Download", "group": "download", "level": "info",
			    "messages": ["one", "two"], "progress": 50.0, "api_start": true, "api_stop": false,
			    "command": "STOP"
			  }
			]
			""";

	private static final String CHANNEL_STATS =
			"{ \"doc_count\": 10, \"active_true\": 8, \"active_false\": 2, \"subscribed_true\": 7, \"subscribed_false\": 3 }";

	private static final String VIDEO_STATS = """
			{
			  "doc_count": 5, "media_size": 1000, "duration": 600, "duration_str": "10:00",
			  "type_videos": { "doc_count": 5, "media_size": 1000, "duration": 600, "duration_str": "10:00" },
			  "type_shorts": null, "type_streams": null,
			  "active_true": { "doc_count": 4, "media_size": 800, "duration": 500, "duration_str": "8:20" },
			  "active_false": { "doc_count": 1, "media_size": 200, "duration": 100, "duration_str": "1:40" }
			}
			""";

	private static final String PLAYLIST_STATS =
			"{ \"doc_count\": 3, \"active_true\": 2, \"active_false\": 1, \"subscribed_true\": 1, \"subscribed_false\": 2 }";

	private static final String DOWNLOAD_STATS =
			"{ \"pending\": 4, \"ignore\": 1, \"pending_videos\": 2, \"pending_shorts\": 1, \"pending_streams\": 1 }";

	private static final String DOWNLOAD_HISTORY =
			"[ { \"date\": \"2024-01-02\", \"count\": 3, \"media_size\": 500 } ]";

	private static final String WATCH_STATS = """
			{
			  "total": { "duration": 600, "duration_str": "10:00", "items": 5 },
			  "unwatched": { "duration": 300, "duration_str": "5:00", "progress": 20.5, "items": 2 },
			  "watched": { "duration": 300, "duration_str": "5:00", "progress": 100.0, "items": 3 }
			}
			""";

	private static final String BIGGEST_CHANNELS = """
			[
			  { "id": "UC123", "name": "Test Channel", "doc_count": 5,
			    "duration": 600, "duration_str": "10:00", "media_size": 1000 }
			]
			""";

	private final JsonMapper jsonMapper = JsonMapper.builder().build();

	private final AtomicReference<String> lastRequest = new AtomicReference<>();

	private HttpServer server;

	@AfterEach
	void stopServer() {
		if (this.server != null) {
			this.server.stop(0);
		}
	}

	@Test
	void listVideosSendsFiltersAndMapsResponse() throws IOException {
		startServer();

		VideoListResponse response = videoTools().listVideos("UC123", "PL1", "views", "desc", "videos", "watched",
				1080, 2);

		assertThat(this.lastRequest.get()).isEqualTo(
				"GET /api/video/?channel=UC123&playlist=PL1&sort=views&order=desc&type=videos&watch=watched&height=1080&page=2");
		assertThat(response.items()).hasSize(1);
		assertThat(response.items().get(0).title()).isEqualTo("Test Video");
		assertThat(response.items().get(0).viewCount()).isEqualTo(1000L);
		assertThat(response.pagination().currentPage()).isEqualTo(2);
		assertThat(response.pagination().nextPages()).containsExactly(3);
	}

	@Test
	void commentAndSimilarToolsHitCorrectPaths() throws IOException {
		startServer();

		List<VideoComment> comments = videoTools().getVideoComments("dQw4w9WgXcQ");

		assertThat(this.lastRequest.get()).isEqualTo("GET /api/video/dQw4w9WgXcQ/comment/");
		assertThat(comments).hasSize(1);
		assertThat(comments.get(0).author()).isEqualTo("Alice");
		assertThat(comments.get(0).replies()).hasSize(1);
		assertThat(comments.get(0).replies().get(0).text()).isEqualTo("reply");

		List<VideoSummary> similar = videoTools().getVideoSimilar("dQw4w9WgXcQ");

		assertThat(this.lastRequest.get()).isEqualTo("GET /api/video/dQw4w9WgXcQ/similar/");
		assertThat(similar).hasSize(1);
		assertThat(similar.get(0).videoId()).isEqualTo("dQw4w9WgXcQ");
	}

	@Test
	void channelToolsHitCorrectPaths() throws IOException {
		startServer();
		ChannelTools tools = channelTools();

		ChannelListResponse channels = tools.listChannels("subscribed", 2);

		assertThat(this.lastRequest.get()).isEqualTo("GET /api/channel/?filter=subscribed&page=2");
		assertThat(channels.items()).hasSize(1);
		assertThat(channels.items().get(0).channelName()).isEqualTo("Test Channel");

		ChannelDetail detail = tools.getChannel("UC123");

		assertThat(this.lastRequest.get()).isEqualTo("GET /api/channel/UC123/");
		assertThat(detail.channelId()).isEqualTo("UC123");
		assertThat(detail.tags()).containsExactly("tech");
		assertThat(detail.tabs()).containsExactly("videos");
		assertThat(detail.overwrites().downloadFormat()).isEqualTo("mp4");

		ChannelDetail found = tools.findChannel("UC123");

		assertThat(this.lastRequest.get()).isEqualTo("GET /api/channel/search/?q=UC123");
		assertThat(found.channelName()).isEqualTo("Test Channel");
	}

	@Test
	void playlistToolsHitCorrectPaths() throws IOException {
		startServer();
		PlaylistTools tools = playlistTools();

		PlaylistListResponse playlists = tools.listPlaylists("UC123", true, "custom", 2);

		assertThat(this.lastRequest.get()).isEqualTo(
				"GET /api/playlist/?channel=UC123&subscribed=true&type=custom&page=2");
		assertThat(playlists.items()).hasSize(1);
		assertThat(playlists.items().get(0).playlistName()).isEqualTo("My List");

		PlaylistDetail detail = tools.getPlaylist("PL123");

		assertThat(this.lastRequest.get()).isEqualTo("GET /api/playlist/PL123/");
		assertThat(detail.playlistId()).isEqualTo("PL123");
		assertThat(detail.entriesCount()).isEqualTo(1);
		assertThat(detail.entries().get(0).title()).isEqualTo("A");
	}

	@Test
	void taskToolsHitCorrectPaths() throws IOException {
		startServer();
		TaskTools tools = taskTools();

		List<TaskResult> all = tools.listTasks();

		assertThat(this.lastRequest.get()).isEqualTo("GET /api/task/by-name/");
		assertThat(all).hasSize(1);
		assertThat(all.get(0).taskId()).isEqualTo("t1");
		assertThat(all.get(0).kwargs()).containsEntry("a", 1);

		List<TaskResult> byName = tools.getTask("download_pending");

		assertThat(this.lastRequest.get()).isEqualTo("GET /api/task/by-name/download_pending/");
		assertThat(byName).hasSize(1);

		List<Schedule> schedules = tools.getSchedule(null);

		assertThat(this.lastRequest.get()).isEqualTo("GET /api/task/schedule/");
		assertThat(schedules).hasSize(1);
		assertThat(schedules.get(0).scheduleHuman()).isEqualTo("daily");

		List<Schedule> single = tools.getSchedule("download_pending");

		assertThat(this.lastRequest.get()).isEqualTo("GET /api/task/schedule/download_pending/");
		assertThat(single).hasSize(1);
		assertThat(single.get(0).config()).containsEntry("days", 90);
	}

	@Test
	void statsToolRoutesAllMetrics() throws IOException {
		startServer();
		Map<String, Class<?>> expected = new LinkedHashMap<>();
		expected.put("channel", StatsResponse.ChannelStats.class);
		expected.put("video", StatsResponse.VideoStats.class);
		expected.put("playlist", StatsResponse.PlaylistStats.class);
		expected.put("download", StatsResponse.DownloadStats.class);
		expected.put("downloadhist", StatsResponse.DownloadHistory.class);
		expected.put("watch", StatsResponse.WatchStats.class);
		expected.put("biggestchannels", StatsResponse.BiggestChannels.class);

		StatsTools tools = statsTools();
		for (Map.Entry<String, Class<?>> entry : expected.entrySet()) {
			StatsResponse response = tools.getStats(entry.getKey());

			assertThat(response).isInstanceOf(entry.getValue());
			assertThat(this.lastRequest.get()).isEqualTo("GET /api/stats/" + entry.getKey() + "/");
		}
	}

	@Test
	void notificationToolFiltersByGroup() throws IOException {
		startServer();
		NotificationTools tools = notificationTools();

		List<Notification> all = tools.listNotifications(null);

		assertThat(this.lastRequest.get()).isEqualTo("GET /api/notification/");
		assertThat(all).hasSize(1);
		assertThat(all.get(0).messages()).containsExactly("one", "two");
		assertThat(all.get(0).apiStart()).isTrue();

		tools.listNotifications("download");

		assertThat(this.lastRequest.get()).isEqualTo("GET /api/notification/?filter=download");
	}

	@Test
	void validatesInputsBeforeCallingHttp() {
		VideoTools videoTools = videoToolsUnreachable();
		assertThatThrownBy(() -> videoTools.listVideos(null, null, "bad", null, null, null, null, null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("sort");
		assertThatThrownBy(() -> videoTools.listVideos(null, null, null, "sideways", null, null, null, null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("order");
		assertThatThrownBy(() -> videoTools.listVideos(null, null, null, null, "bad", null, null, null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("type");
		assertThatThrownBy(() -> videoTools.listVideos(null, null, null, null, null, "bad", null, null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("watch");
		assertThatThrownBy(() -> videoTools.listVideos(null, null, null, null, null, null, 0, null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("height");
		assertThatThrownBy(() -> videoTools.listVideos(null, null, null, null, null, null, null, 0))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("page");
		assertThatThrownBy(() -> videoTools.getVideoComments("../x"))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("videoId");

		ChannelTools channelTools = channelToolsUnreachable();
		assertThatThrownBy(() -> channelTools.listChannels("bad", null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("filter");
		assertThatThrownBy(() -> channelTools.listChannels(null, 0))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("page");
		assertThatThrownBy(() -> channelTools.getChannel("bad/id"))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("channelId");
		assertThatThrownBy(() -> channelTools.findChannel(" "))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("q");

		PlaylistTools playlistTools = playlistToolsUnreachable();
		assertThatThrownBy(() -> playlistTools.listPlaylists(null, null, "bad", null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("type");
		assertThatThrownBy(() -> playlistTools.listPlaylists(null, null, null, 0))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("page");
		assertThatThrownBy(() -> playlistTools.getPlaylist("../x"))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("playlistId");

		assertThatThrownBy(() -> taskToolsUnreachable().getTask("../x"))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("taskName");
		assertThatThrownBy(() -> statsToolsUnreachable().getStats("bad"))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("metric");
		assertThatThrownBy(() -> statsToolsUnreachable().getStats(null))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("metric");
		assertThatThrownBy(() -> notificationToolsUnreachable().listNotifications("bad"))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("filter");
	}

	private void startServer() throws IOException {
		this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		this.server.createContext("/", (exchange) -> {
			String path = exchange.getRequestURI().getPath();
			String query = exchange.getRequestURI().getRawQuery();
			this.lastRequest.set("GET " + path + ((query != null) ? "?" + query : ""));
			String body = switch (path) {
				case "/api/video/" -> VIDEO_LIST;
				case "/api/video/dQw4w9WgXcQ/comment/" -> COMMENTS;
				case "/api/video/dQw4w9WgXcQ/similar/" -> SIMILAR;
				case "/api/channel/" -> CHANNEL_LIST;
				case "/api/channel/UC123/", "/api/channel/search/" -> CHANNEL;
				case "/api/playlist/" -> PLAYLIST_LIST;
				case "/api/playlist/PL123/" -> PLAYLIST;
				case "/api/task/by-name/", "/api/task/by-name/download_pending/" -> TASKS;
				case "/api/task/schedule/" -> "[" + SCHEDULE + "]";
				case "/api/task/schedule/download_pending/" -> SCHEDULE;
				case "/api/notification/" -> NOTIFICATIONS;
				case "/api/stats/channel/" -> CHANNEL_STATS;
				case "/api/stats/video/" -> VIDEO_STATS;
				case "/api/stats/playlist/" -> PLAYLIST_STATS;
				case "/api/stats/download/" -> DOWNLOAD_STATS;
				case "/api/stats/downloadhist/" -> DOWNLOAD_HISTORY;
				case "/api/stats/watch/" -> WATCH_STATS;
				case "/api/stats/biggestchannels/" -> BIGGEST_CHANNELS;
				default -> "{}";
			};
			byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(200, bytes.length);
			try (OutputStream out = exchange.getResponseBody()) {
				out.write(bytes);
			}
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

	private VideoTools videoTools() {
		return new VideoTools(client());
	}

	private VideoTools videoToolsUnreachable() {
		return new VideoTools(unreachableClient());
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

	private TaskTools taskTools() {
		return new TaskTools(client());
	}

	private TaskTools taskToolsUnreachable() {
		return new TaskTools(unreachableClient());
	}

	private StatsTools statsTools() {
		return new StatsTools(client());
	}

	private StatsTools statsToolsUnreachable() {
		return new StatsTools(unreachableClient());
	}

	private NotificationTools notificationTools() {
		return new NotificationTools(client());
	}

	private NotificationTools notificationToolsUnreachable() {
		return new NotificationTools(unreachableClient());
	}

}
