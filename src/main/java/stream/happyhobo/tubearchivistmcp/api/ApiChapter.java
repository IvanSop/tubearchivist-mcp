package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Video chapter item.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiChapter(
		@JsonProperty("startTime") Integer startTime,
		@JsonProperty("endTime") Integer endTime,
		String text) {

}
