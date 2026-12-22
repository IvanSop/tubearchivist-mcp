package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * One item from GET /api/stats/biggestchannels/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiBiggestChannelItem(
		String id,
		String name,
		@JsonProperty("doc_count") Integer docCount,
		Long duration,
		@JsonProperty("duration_str") String durationStr,
		@JsonProperty("media_size") Long mediaSize) {

}
