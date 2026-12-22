package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Update notification inside the ping response.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiPingUpdate(
		Boolean status,
		String version,
		@JsonProperty("is_breaking") Boolean isBreaking) {

}
