package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Total watch duration statistics.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiWatchTotalStats(
		Long duration,
		@JsonProperty("duration_str") String durationStr,
		Integer items) {

}
