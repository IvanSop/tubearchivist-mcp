package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Response from GET /api/ping/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiPing(
		String response,
		Integer user,
		String version,
		@JsonProperty("ta_update") ApiPingUpdate taUpdate) {

}
