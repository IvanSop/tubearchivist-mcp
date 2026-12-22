package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Playback state attached to a video.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiPlayer(
		Boolean watched,
		@JsonProperty("watched_date") Long watchedDate,
		Integer duration,
		@JsonProperty("duration_str") String durationStr,
		Double progress,
		Double position) {

}
