package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Watched/unwatched watch statistics.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiWatchItemStats(
		Long duration,
		@JsonProperty("duration_str") String durationStr,
		Double progress,
		Integer items) {

}
