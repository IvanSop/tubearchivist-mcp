package stream.happyhobo.tubearchivistmcp.model;

import stream.happyhobo.tubearchivistmcp.api.ApiChannel;

/**
 * Compact channel representation for search results.
 */
public record ChannelSummary(
		String channelId,
		String channelName,
		String description,
		Boolean active,
		Boolean subscribed,
		Long subscriberCount) {

	public static ChannelSummary from(ApiChannel channel) {
		return new ChannelSummary(
				channel.channelId(),
				channel.name(),
				channel.description(),
				channel.active(),
				channel.subscribed(),
				channel.subscriberCount());
	}

}
