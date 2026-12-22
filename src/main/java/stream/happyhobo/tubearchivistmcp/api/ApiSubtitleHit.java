package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Full-text subtitle search hit. The search endpoint is not described by the
 * OpenAPI schema; this follows the backend's processed subtitle document.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiSubtitleHit(
		@JsonProperty("youtube_id") String youtubeId,
		String title,
		@JsonProperty("subtitle_channel") String channelName,
		@JsonProperty("subtitle_channel_id") String channelId,
		@JsonProperty("subtitle_lang") String language,
		@JsonProperty("subtitle_start") String start,
		@JsonProperty("subtitle_end") String end,
		@JsonProperty("subtitle_line") String line,
		@JsonProperty("subtitle_source") String source,
		@JsonProperty("subtitle_fragment_id") String fragmentId,
		@JsonProperty("subtitle_index") Integer index,
		@JsonProperty("subtitle_last_refresh") Long lastRefresh,
		@JsonProperty("_index") String searchIndex,
		@JsonProperty("_score") Double score) {

}
