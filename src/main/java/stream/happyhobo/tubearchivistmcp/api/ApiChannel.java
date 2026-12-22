package stream.happyhobo.tubearchivistmcp.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Channel object returned by channel list/detail and nested in videos.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiChannel(
		@JsonProperty("channel_id") String channelId,
		@JsonProperty("channel_active") Boolean active,
		@JsonProperty("channel_banner_url") String bannerUrl,
		@JsonProperty("channel_thumb_url") String thumbUrl,
		@JsonProperty("channel_tvart_url") String tvartUrl,
		@JsonProperty("channel_description") String description,
		@JsonProperty("channel_last_refresh") String lastRefresh,
		@JsonProperty("channel_name") String name,
		@JsonProperty("channel_overwrites") ApiChannelOverwrite overwrites,
		@JsonProperty("channel_subs") Long subscriberCount,
		@JsonProperty("channel_subscribed") Boolean subscribed,
		@JsonProperty("channel_tags") List<String> tags,
		@JsonProperty("channel_tabs") List<String> tabs,
		@JsonProperty("_index") String index,
		@JsonProperty("_score") Double score) {

}
