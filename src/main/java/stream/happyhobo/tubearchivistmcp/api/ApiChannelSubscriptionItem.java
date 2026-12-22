package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * One channel subscribe/unsubscribe entry.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiChannelSubscriptionItem(
		@JsonProperty("channel_id") String channelId,
		@JsonProperty("channel_subscribed") Boolean channelSubscribed) {

}
