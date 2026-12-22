package stream.happyhobo.tubearchivistmcp.model;

import org.junit.jupiter.api.Test;

import stream.happyhobo.tubearchivistmcp.api.ApiDownloadList;
import stream.happyhobo.tubearchivistmcp.api.ApiPing;
import stream.happyhobo.tubearchivistmcp.api.ApiSearchResponse;
import stream.happyhobo.tubearchivistmcp.api.ApiVideo;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;

class ResponseMappingTests {

	private final JsonMapper jsonMapper = JsonMapper.builder().build();

	@Test
	void mapsVideoSummaryAndDetail() throws Exception {
		ApiVideo video = this.jsonMapper.readValue("""
				{
				  "youtube_id": "dQw4w9WgXcQ",
				  "title": "Test Video",
				  "description": "A description",
				  "active": true,
				  "category": ["Tech", "Education"],
				  "channel": { "channel_id": "UC123", "channel_name": "Test Channel" },
				  "comment_count": 12,
				  "date_downloaded": 1700000000,
				  "player": {
				    "watched": true,
				    "duration": 600,
				    "duration_str": "10:00",
				    "progress": 42.5,
				    "position": 255.0
				  },
				  "published": "2024-01-02",
				  "stats": { "view_count": 1000, "like_count": 50, "dislike_count": 2 },
				  "tags": ["java", "spring"],
				  "vid_type": "videos",
				  "playlist": ["PL1", "PL2"],
				  "chapters": [ { "startTime": 0, "endTime": 15, "text": "Intro" } ]
				}
				""", ApiVideo.class);

		VideoSummary summary = VideoSummary.from(video);

		assertThat(summary.videoId()).isEqualTo("dQw4w9WgXcQ");
		assertThat(summary.title()).isEqualTo("Test Video");
		assertThat(summary.channelId()).isEqualTo("UC123");
		assertThat(summary.channelName()).isEqualTo("Test Channel");
		assertThat(summary.published()).isEqualTo("2024-01-02");
		assertThat(summary.durationSeconds()).isEqualTo(600);
		assertThat(summary.durationText()).isEqualTo("10:00");
		assertThat(summary.watched()).isTrue();
		assertThat(summary.progressPercent()).isEqualTo(42.5);
		assertThat(summary.videoType()).isEqualTo("videos");
		assertThat(summary.viewCount()).isEqualTo(1000);

		VideoDetail detail = VideoDetail.from(video);

		assertThat(detail.description()).isEqualTo("A description");
		assertThat(detail.downloadedAt()).isEqualTo(1700000000L);
		assertThat(detail.positionSeconds()).isEqualTo(255.0);
		assertThat(detail.likeCount()).isEqualTo(50);
		assertThat(detail.dislikeCount()).isEqualTo(2);
		assertThat(detail.commentCount()).isEqualTo(12);
		assertThat(detail.tags()).containsExactly("java", "spring");
		assertThat(detail.categories()).containsExactly("Tech", "Education");
		assertThat(detail.playlistIds()).containsExactly("PL1", "PL2");
		assertThat(detail.chapters()).hasSize(1);
		assertThat(detail.chapters().get(0).startSeconds()).isEqualTo(0);
		assertThat(detail.chapters().get(0).endSeconds()).isEqualTo(15);
		assertThat(detail.chapters().get(0).text()).isEqualTo("Intro");
	}

	@Test
	void mapsSearchGroupsToSummaries() throws Exception {
		ApiSearchResponse search = this.jsonMapper.readValue("""
				{
				  "queryType": "simple",
				  "results": {
				    "video_results": [
				      {
				        "youtube_id": "dQw4w9WgXcQ",
				        "title": "Test Video",
				        "channel": { "channel_id": "UC123", "channel_name": "Test Channel" },
				        "published": "2024-01-02",
				        "vid_type": "videos",
				        "player": { "watched": false, "duration": 600, "duration_str": "10:00" },
				        "stats": { "view_count": 1000 }
				      }
				    ],
				    "channel_results": [
				      {
				        "channel_id": "UC123",
				        "channel_name": "Test Channel",
				        "channel_description": "Channel description",
				        "channel_active": true,
				        "channel_subscribed": true,
				        "channel_subs": 1234
				      }
				    ],
				    "playlist_results": [
				      {
				        "playlist_id": "PL1",
				        "playlist_name": "My List",
				        "playlist_channel": "Test Channel",
				        "playlist_channel_id": "UC123",
				        "playlist_description": "Playlist description",
				        "playlist_active": true,
				        "playlist_subscribed": false,
				        "playlist_type": "custom",
				        "playlist_entries": [ { "youtube_id": "a" }, { "youtube_id": "b" } ]
				      }
				    ],
				    "fulltext_results": [
				      {
				        "youtube_id": "dQw4w9WgXcQ",
				        "title": "Test Video",
				        "subtitle_channel": "Test Channel",
				        "subtitle_channel_id": "UC123",
				        "subtitle_lang": "en",
				        "subtitle_start": "1.5",
				        "subtitle_end": "4.0",
				        "subtitle_line": "hello **world**",
				        "subtitle_source": "auto",
				        "_score": 3.25
				      }
				    ]
				  }
				}
				""", ApiSearchResponse.class);

		SearchResponse response = SearchResponse.from(search);

		assertThat(response.queryType()).isEqualTo("simple");
		assertThat(response.results().videoResults()).hasSize(1);
		assertThat(response.results().videoResults().get(0).videoId()).isEqualTo("dQw4w9WgXcQ");
		assertThat(response.results().channelResults()).hasSize(1);
		assertThat(response.results().channelResults().get(0).subscriberCount()).isEqualTo(1234);
		assertThat(response.results().playlistResults()).hasSize(1);
		assertThat(response.results().playlistResults().get(0).entriesCount()).isEqualTo(2);
		assertThat(response.results().fulltextResults()).hasSize(1);
		SubtitleHit hit = response.results().fulltextResults().get(0);
		assertThat(hit.videoId()).isEqualTo("dQw4w9WgXcQ");
		assertThat(hit.channelId()).isEqualTo("UC123");
		assertThat(hit.language()).isEqualTo("en");
		assertThat(hit.line()).isEqualTo("hello **world**");
		assertThat(hit.score()).isEqualTo(3.25);
	}

	@Test
	void mapsDownloadQueueAndPagination() throws Exception {
		ApiDownloadList list = this.jsonMapper.readValue("""
				{
				  "data": [
				    {
				      "youtube_id": "dQw4w9WgXcQ",
				      "title": "Test Video",
				      "channel_id": "UC123",
				      "channel_name": "Test Channel",
				      "channel_indexed": true,
				      "duration": "10:00",
				      "published": "2024-01-02",
				      "status": "pending",
				      "timestamp": 1700000000,
				      "message": "",
				      "vid_type": "videos",
				      "auto_start": true
				    }
				  ],
				  "paginate": {
				    "page_size": 25,
				    "page_from": 0,
				    "prev_pages": null,
				    "current_page": 1,
				    "max_hits": true,
				    "params": "channel=UC123",
				    "last_page": 1,
				    "next_pages": null,
				    "total_hits": 1
				  }
				}
				""", ApiDownloadList.class);

		DownloadListResponse response = DownloadListResponse.from(list);

		assertThat(response.items()).hasSize(1);
		DownloadQueueItem item = response.items().get(0);
		assertThat(item.videoId()).isEqualTo("dQw4w9WgXcQ");
		assertThat(item.channelName()).isEqualTo("Test Channel");
		assertThat(item.channelIndexed()).isTrue();
		assertThat(item.duration()).isEqualTo("10:00");
		assertThat(item.status()).isEqualTo("pending");
		assertThat(item.timestamp()).isEqualTo(1700000000L);
		assertThat(item.autoStart()).isTrue();
		assertThat(response.pagination()).isNotNull();
		assertThat(response.pagination().pageSize()).isEqualTo(25);
		assertThat(response.pagination().currentPage()).isEqualTo(1);
		assertThat(response.pagination().prevPages()).isEmpty();
		assertThat(response.pagination().nextPages()).isEmpty();
		assertThat(response.pagination().totalHits()).isEqualTo(1);
	}

	@Test
	void serializesModelsWithCamelCaseNames() throws Exception {
		VideoSummary summary = new VideoSummary("dQw4w9WgXcQ", "Test Video", "UC123", "Test Channel",
				"2024-01-02", 600, "10:00", true, 42.5, "videos", 1000L);

		String json = this.jsonMapper.writeValueAsString(summary);

		assertThat(json).contains("\"videoId\":\"dQw4w9WgXcQ\"")
			.contains("\"durationSeconds\":600")
			.contains("\"progressPercent\":42.5");
	}

	@Test
	void handlesMissingFieldsAndNullNodes() throws Exception {
		ApiSearchResponse emptyApi = this.jsonMapper.readValue("{\"results\":{}}", ApiSearchResponse.class);
		SearchResponse empty = SearchResponse.from(emptyApi);

		assertThat(empty.queryType()).isNull();
		assertThat(empty.results().videoResults()).isEmpty();
		assertThat(empty.results().channelResults()).isEmpty();
		assertThat(empty.results().playlistResults()).isEmpty();
		assertThat(empty.results().fulltextResults()).isEmpty();

		ApiVideo missingApi = this.jsonMapper.readValue("{}", ApiVideo.class);
		VideoDetail missing = VideoDetail.from(missingApi);
		assertThat(missing.videoId()).isNull();
		assertThat(missing.tags()).isEmpty();
		assertThat(missing.chapters()).isEmpty();
		assertThat(Pagination.from(null)).isNull();
		assertThat(DownloadListResponse.from(null).items()).isEmpty();

		ApiPing ping = this.jsonMapper.readValue("{\"version\":\"0.6.2\",\"user\":1}", ApiPing.class);
		assertThat(SystemStatusResponse.PingStatus.from(ping).version()).isEqualTo("0.6.2");
		assertThat(SystemStatusResponse.PingStatus.from(ping).user()).isEqualTo(1);
	}

}
