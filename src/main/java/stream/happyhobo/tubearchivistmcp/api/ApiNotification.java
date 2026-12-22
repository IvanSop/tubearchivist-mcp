package stream.happyhobo.tubearchivistmcp.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Notification message stored in Redis.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiNotification(
		String id,
		String title,
		String group,
		@JsonProperty("api_start") Boolean apiStart,
		@JsonProperty("api_stop") Boolean apiStop,
		String level,
		List<String> messages,
		Double progress,
		String command) {

}
