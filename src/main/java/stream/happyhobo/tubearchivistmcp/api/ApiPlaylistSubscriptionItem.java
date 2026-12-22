package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * One playlist subscription entry.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiPlaylistSubscriptionItem(
		@JsonProperty("playlist_id") String playlistId,
		@JsonProperty("playlist_subscribed") Boolean playlistSubscribed) {

}
