package stream.happyhobo.tubearchivistmcp.model;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import stream.happyhobo.tubearchivistmcp.api.ApiBiggestChannelItem;
import stream.happyhobo.tubearchivistmcp.api.ApiChannel;
import stream.happyhobo.tubearchivistmcp.api.ApiChannelList;
import stream.happyhobo.tubearchivistmcp.api.ApiChannelStats;
import stream.happyhobo.tubearchivistmcp.api.ApiComment;
import stream.happyhobo.tubearchivistmcp.api.ApiDownloadHistItem;
import stream.happyhobo.tubearchivistmcp.api.ApiDownloadStats;
import stream.happyhobo.tubearchivistmcp.api.ApiNotification;
import stream.happyhobo.tubearchivistmcp.api.ApiPlaylist;
import stream.happyhobo.tubearchivistmcp.api.ApiPlaylistStats;
import stream.happyhobo.tubearchivistmcp.api.ApiSchedule;
import stream.happyhobo.tubearchivistmcp.api.ApiTaskResult;
import stream.happyhobo.tubearchivistmcp.api.ApiVideoList;
import stream.happyhobo.tubearchivistmcp.api.ApiVideoStats;
import stream.happyhobo.tubearchivistmcp.api.ApiWatchStats;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;

class ReadModelMappingTests {

	private final JsonMapper jsonMapper = JsonMapper.builder().build();

	@Test
	void mapsCommentThreads() throws Exception {
		ApiComment[] comments = this.jsonMapper.readValue("""
				[
				  {
				    "comment_id": "c1",
				    "comment_author": "Alice",
				    "comment_author_id": "UCa",
				    "comment_author_is_uploader": false,
				    "comment_text": "hello",
				    "comment_likecount": 5,
				    "comment_parent": "root",
				    "comment_time_text": "1 day ago",
				    "comment_timestamp": 1700000000,
				    "comment_replies": [
				      { "comment_id": "c2", "comment_author": "Bob", "comment_text": "reply", "comment_parent": "c1" }
				    ]
				  }
				]
				""", ApiComment[].class);

		List<VideoComment> mapped = Arrays.stream(comments).map(VideoComment::from).toList();

		assertThat(mapped).hasSize(1);
		VideoComment comment = mapped.get(0);
		assertThat(comment.commentId()).isEqualTo("c1");
		assertThat(comment.author()).isEqualTo("Alice");
		assertThat(comment.likeCount()).isEqualTo(5);
		assertThat(comment.replies()).hasSize(1);
		assertThat(comment.replies().get(0).author()).isEqualTo("Bob");
		assertThat(comment.replies().get(0).replies()).isEmpty();
	}

	@Test
	void mapsPaginatedLists() throws Exception {
		ApiVideoList videos = this.jsonMapper.readValue("""
				{
				  "data": [
				    {
				      "youtube_id": "dQw4w9WgXcQ",
				      "title": "Test Video",
				      "channel": { "channel_id": "UC123", "channel_name": "Test Channel" },
				      "published": "2024-01-02",
				      "vid_type": "videos",
				      "player": { "watched": true, "duration": 600, "duration_str": "10:00" }
				    }
				  ],
				  "paginate": {
				    "page_size": 25, "page_from": 0, "prev_pages": null, "current_page": 2,
				    "max_hits": false, "params": "", "last_page": 3, "next_pages": [3], "total_hits": 50
				  }
				}
				""", ApiVideoList.class);
		ApiChannelList channels = this.jsonMapper.readValue("""
				{
				  "data": [
				    { "channel_id": "UC123", "channel_name": "Test Channel", "channel_active": true,
				      "channel_subscribed": true, "channel_subs": 1234 }
				  ],
				  "paginate": { "current_page": 1, "last_page": 1, "page_size": 25, "page_from": 0,
				    "max_hits": false, "params": "", "total_hits": 1 }
				}
				""", ApiChannelList.class);

		VideoListResponse videoResponse = VideoListResponse.from(videos);
		ChannelListResponse channelResponse = ChannelListResponse.from(channels);

		assertThat(videoResponse.items()).hasSize(1);
		assertThat(videoResponse.items().get(0).title()).isEqualTo("Test Video");
		assertThat(videoResponse.pagination().currentPage()).isEqualTo(2);
		assertThat(videoResponse.pagination().nextPages()).containsExactly(3);
		assertThat(videoResponse.pagination().totalHits()).isEqualTo(50);
		assertThat(channelResponse.items()).hasSize(1);
		assertThat(channelResponse.items().get(0).subscriberCount()).isEqualTo(1234);
		assertThat(channelResponse.pagination().currentPage()).isEqualTo(1);
	}

	@Test
	void mapsChannelAndPlaylistDetails() throws Exception {
		ApiChannel channel = this.jsonMapper.readValue("""
				{
				  "channel_id": "UC123",
				  "channel_name": "Test Channel",
				  "channel_description": "Channel description",
				  "channel_active": true,
				  "channel_subscribed": true,
				  "channel_subs": 1234,
				  "channel_tags": ["tech", "java"],
				  "channel_tabs": ["videos", "shorts"],
				  "channel_overwrites": { "download_format": "mp4", "autodelete_days": 30 }
				}
				""", ApiChannel.class);
		ApiPlaylist playlist = this.jsonMapper.readValue("""
				{
				  "playlist_id": "PL123",
				  "playlist_name": "My List",
				  "playlist_channel": "Test Channel",
				  "playlist_channel_id": "UC123",
				  "playlist_description": "Playlist description",
				  "playlist_active": true,
				  "playlist_subscribed": false,
				  "playlist_sort_order": "top",
				  "playlist_type": "custom",
				  "playlist_thumbnail": "/media/thumb/playlist/PL123.jpg",
				  "playlist_entries": [
				    { "youtube_id": "a", "title": "A", "uploader": "U", "idx": 0, "downloaded": true }
				  ]
				}
				""", ApiPlaylist.class);

		ChannelDetail detail = ChannelDetail.from(channel);

		assertThat(detail.channelId()).isEqualTo("UC123");
		assertThat(detail.tags()).containsExactly("tech", "java");
		assertThat(detail.tabs()).containsExactly("videos", "shorts");
		assertThat(detail.overwrites().downloadFormat()).isEqualTo("mp4");
		assertThat(detail.overwrites().autodeleteDays()).isEqualTo(30);

		PlaylistDetail playlistDetail = PlaylistDetail.from(playlist);

		assertThat(playlistDetail.playlistId()).isEqualTo("PL123");
		assertThat(playlistDetail.sortOrder()).isEqualTo("top");
		assertThat(playlistDetail.entriesCount()).isEqualTo(1);
		assertThat(playlistDetail.entries().get(0).videoId()).isEqualTo("a");
		assertThat(playlistDetail.entries().get(0).downloaded()).isTrue();
	}

	@Test
	void mapsTasksSchedulesAndNotifications() throws Exception {
		ApiTaskResult task = this.jsonMapper.readValue("""
				{
				  "task_id": "t1",
				  "name": "download_pending",
				  "status": "SUCCESS",
				  "result": "ok",
				  "date_done": "2024-01-02T00:00:00",
				  "args": ["x"],
				  "kwargs": { "a": 1 },
				  "children": ["c"],
				  "worker": "w",
				  "retries": 0,
				  "queue": "q",
				  "traceback": null
				}
				""", ApiTaskResult.class);
		ApiSchedule schedule = this.jsonMapper.readValue("""
				{
				  "name": "download_pending",
				  "schedule": "0 0 * * *",
				  "schedule_human": "daily",
				  "last_run_at": "2024-01-02T00:00:00Z",
				  "config": { "days": 90 }
				}
				""", ApiSchedule.class);
		ApiNotification notification = this.jsonMapper.readValue("""
				{
				  "id": "n1",
				  "title": "Download",
				  "group": "download",
				  "level": "info",
				  "messages": ["one", "two"],
				  "progress": 50.0,
				  "api_start": true,
				  "api_stop": false,
				  "command": "STOP"
				}
				""", ApiNotification.class);

		TaskResult taskResult = TaskResult.from(task);
		assertThat(taskResult.taskId()).isEqualTo("t1");
		assertThat(taskResult.status()).isEqualTo("SUCCESS");
		assertThat(taskResult.args()).containsExactly("x");
		assertThat(taskResult.kwargs()).containsEntry("a", 1);
		assertThat(taskResult.children()).containsExactly("c");

		Schedule mappedSchedule = Schedule.from(schedule);
		assertThat(mappedSchedule.scheduleHuman()).isEqualTo("daily");
		assertThat(mappedSchedule.config()).containsEntry("days", 90);

		Notification mappedNotification = Notification.from(notification);
		assertThat(mappedNotification.group()).isEqualTo("download");
		assertThat(mappedNotification.messages()).containsExactly("one", "two");
		assertThat(mappedNotification.apiStart()).isTrue();
	}

	@Test
	void mapsAllStatsResponses() throws Exception {
		StatsResponse.ChannelStats channel = StatsResponse.ChannelStats.from(
				this.jsonMapper.readValue("""
						{ "doc_count": 10, "active_true": 8, "active_false": 2,
						  "subscribed_true": 7, "subscribed_false": 3 }
						""", ApiChannelStats.class));
		StatsResponse.PlaylistStats playlist = StatsResponse.PlaylistStats.from(
				this.jsonMapper.readValue("""
						{ "doc_count": 3, "active_true": 2, "active_false": 1,
						  "subscribed_true": 1, "subscribed_false": 2 }
						""", ApiPlaylistStats.class));
		StatsResponse.DownloadStats download = StatsResponse.DownloadStats.from(
				this.jsonMapper.readValue("""
						{ "pending": 4, "ignore": 1, "pending_videos": 2,
						  "pending_shorts": 1, "pending_streams": 1 }
						""", ApiDownloadStats.class));
		StatsResponse.VideoStats video = StatsResponse.VideoStats.from(
				this.jsonMapper.readValue("""
						{
						  "doc_count": 5, "media_size": 1000, "duration": 600, "duration_str": "10:00",
						  "type_videos": { "doc_count": 5, "media_size": 1000, "duration": 600, "duration_str": "10:00" },
						  "type_shorts": null, "type_streams": null,
						  "active_true": { "doc_count": 4, "media_size": 800, "duration": 500, "duration_str": "8:20" },
						  "active_false": { "doc_count": 1, "media_size": 200, "duration": 100, "duration_str": "1:40" }
						}
						""", ApiVideoStats.class));
		StatsResponse.WatchStats watch = StatsResponse.WatchStats.from(
				this.jsonMapper.readValue("""
						{
						  "total": { "duration": 600, "duration_str": "10:00", "items": 5 },
						  "unwatched": { "duration": 300, "duration_str": "5:00", "progress": 20.5, "items": 2 },
						  "watched": { "duration": 300, "duration_str": "5:00", "progress": 100.0, "items": 3 }
						}
						""", ApiWatchStats.class));
		StatsResponse.DownloadHistory history = StatsResponse.DownloadHistory.from(
				this.jsonMapper.readValue("""
						[ { "date": "2024-01-02", "count": 3, "media_size": 500 } ]
						""", ApiDownloadHistItem[].class));
		StatsResponse.BiggestChannels biggest = StatsResponse.BiggestChannels.from(
				this.jsonMapper.readValue("""
						[ { "id": "UC123", "name": "Test Channel", "doc_count": 5,
						    "duration": 600, "duration_str": "10:00", "media_size": 1000 } ]
						""", ApiBiggestChannelItem[].class));

		assertThat(channel.docCount()).isEqualTo(10);
		assertThat(channel.subscribedTrue()).isEqualTo(7);
		assertThat(playlist.docCount()).isEqualTo(3);
		assertThat(download.pendingVideos()).isEqualTo(2);
		assertThat(video.typeVideos().docCount()).isEqualTo(5);
		assertThat(video.typeShorts()).isNull();
		assertThat(video.activeFalse().durationStr()).isEqualTo("1:40");
		assertThat(watch.total().items()).isEqualTo(5);
		assertThat(watch.watched().progress()).isEqualTo(100.0);
		assertThat(history.items()).hasSize(1);
		assertThat(history.items().get(0).mediaSize()).isEqualTo(500L);
		assertThat(biggest.channels()).hasSize(1);
		assertThat(biggest.channels().get(0).channelName()).isEqualTo("Test Channel");
	}

}
