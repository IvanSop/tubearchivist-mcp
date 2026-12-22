package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Per-video-type or per-active-state statistics.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiVideoStatsItem(
		@JsonProperty("doc_count") Integer docCount,
		@JsonProperty("media_size") Long mediaSize,
		Long duration,
		@JsonProperty("duration_str") String durationStr) {

}
