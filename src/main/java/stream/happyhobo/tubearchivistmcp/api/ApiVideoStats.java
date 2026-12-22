package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Response from GET /api/stats/video/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiVideoStats(
		@JsonProperty("doc_count") Integer docCount,
		@JsonProperty("media_size") Long mediaSize,
		Long duration,
		@JsonProperty("duration_str") String durationStr,
		@JsonProperty("type_videos") ApiVideoStatsItem typeVideos,
		@JsonProperty("type_shorts") ApiVideoStatsItem typeShorts,
		@JsonProperty("type_streams") ApiVideoStatsItem typeStreams,
		@JsonProperty("active_true") ApiVideoStatsItem activeTrue,
		@JsonProperty("active_false") ApiVideoStatsItem activeFalse) {

}
