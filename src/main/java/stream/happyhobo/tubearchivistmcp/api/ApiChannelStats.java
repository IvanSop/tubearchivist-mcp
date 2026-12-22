package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Response from GET /api/stats/channel/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiChannelStats(
		@JsonProperty("doc_count") Integer docCount,
		@JsonProperty("active_true") Integer activeTrue,
		@JsonProperty("active_false") Integer activeFalse,
		@JsonProperty("subscribed_true") Integer subscribedTrue,
		@JsonProperty("subscribed_false") Integer subscribedFalse) {

}
