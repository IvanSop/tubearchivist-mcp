package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Request and echoed response for POST /api/channel/{channel_id}/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiChannelUpdate(
		@JsonProperty("channel_subscribed") Boolean channelSubscribed,
		@JsonProperty("channel_overwrites") ApiChannelOverwrite channelOverwrites) {

}
