package stream.happyhobo.tubearchivistmcp.model;

import java.util.List;

import stream.happyhobo.tubearchivistmcp.api.ApiChannel;
import stream.happyhobo.tubearchivistmcp.api.ApiChannelOverwrite;

/**
 * Full channel metadata.
 */
public record ChannelDetail(
		String channelId,
		String channelName,
		String description,
		Boolean active,
		Boolean subscribed,
		Long subscriberCount,
		List<String> tags,
		List<String> tabs,
		ChannelOverwrite overwrites) {

	public static ChannelDetail from(ApiChannel channel) {
		return new ChannelDetail(
				channel.channelId(),
				channel.name(),
				channel.description(),
				channel.active(),
				channel.subscribed(),
				channel.subscriberCount(),
				(channel.tags() != null) ? channel.tags() : List.of(),
				(channel.tabs() != null) ? channel.tabs() : List.of(),
				ChannelOverwrite.from(channel.overwrites()));
	}

	public record ChannelOverwrite(
			String downloadFormat,
			Integer autodeleteDays,
			Boolean indexPlaylists,
			Boolean integrateSponsorblock,
			Integer subscriptionsChannelSize,
			Integer subscriptionsLiveChannelSize,
			Integer subscriptionsShortsChannelSize) {

		static ChannelOverwrite from(ApiChannelOverwrite overwrite) {
			if (overwrite == null) {
				return null;
			}
			return new ChannelOverwrite(
					overwrite.downloadFormat(),
					overwrite.autodeleteDays(),
					overwrite.indexPlaylists(),
					overwrite.integrateSponsorblock(),
					overwrite.subscriptionsChannelSize(),
					overwrite.subscriptionsLiveChannelSize(),
					overwrite.subscriptionsShortsChannelSize());
		}

	}

}
