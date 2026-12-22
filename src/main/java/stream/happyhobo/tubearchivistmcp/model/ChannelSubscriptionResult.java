package stream.happyhobo.tubearchivistmcp.model;

import java.util.List;

/**
 * Result of a bulk channel subscribe/unsubscribe request.
 */
public record ChannelSubscriptionResult(List<String> channelIds, boolean subscribed) {

}
