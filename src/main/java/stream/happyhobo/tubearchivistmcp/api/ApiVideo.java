package stream.happyhobo.tubearchivistmcp.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Full video document returned by GET /api/video/{video_id}/ and search.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiVideo(
		Boolean active,
		List<String> category,
		ApiChannel channel,
		@JsonProperty("comment_count") Long commentCount,
		@JsonProperty("date_downloaded") Long dateDownloaded,
		String description,
		@JsonProperty("media_size") Long mediaSize,
		@JsonProperty("media_url") String mediaUrl,
		ApiPlayer player,
		List<String> playlist,
		String published,
		ApiSponsorBlock sponsorblock,
		ApiStats stats,
		List<ApiStreamItem> streams,
		List<ApiSubtitleItem> subtitles,
		List<String> tags,
		String title,
		@JsonProperty("vid_last_refresh") String lastRefresh,
		@JsonProperty("vid_thumb_url") String thumbUrl,
		@JsonProperty("vid_type") String videoType,
		@JsonProperty("youtube_id") String youtubeId,
		List<ApiChapter> chapters,
		@JsonProperty("_index") String index,
		@JsonProperty("_score") Double score) {

}
