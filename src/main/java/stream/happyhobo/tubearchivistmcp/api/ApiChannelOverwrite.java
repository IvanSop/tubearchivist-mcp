package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Per-channel overrides of archive settings.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiChannelOverwrite(
		@JsonProperty("download_format") String downloadFormat,
		@JsonProperty("autodelete_days") Integer autodeleteDays,
		@JsonProperty("index_playlists") Boolean indexPlaylists,
		@JsonProperty("integrate_sponsorblock") Boolean integrateSponsorblock,
		@JsonProperty("subscriptions_channel_size") Integer subscriptionsChannelSize,
		@JsonProperty("subscriptions_live_channel_size") Integer subscriptionsLiveChannelSize,
		@JsonProperty("subscriptions_shorts_channel_size") Integer subscriptionsShortsChannelSize) {

}
