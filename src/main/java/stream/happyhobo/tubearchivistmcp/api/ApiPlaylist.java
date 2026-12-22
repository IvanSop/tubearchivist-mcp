package stream.happyhobo.tubearchivistmcp.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Playlist document returned by playlist endpoints and search.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiPlaylist(
		@JsonProperty("playlist_active") Boolean active,
		@JsonProperty("playlist_channel") String channelName,
		@JsonProperty("playlist_channel_id") String channelId,
		@JsonProperty("playlist_description") String description,
		@JsonProperty("playlist_entries") List<ApiPlaylistEntry> entries,
		@JsonProperty("playlist_id") String playlistId,
		@JsonProperty("playlist_last_refresh") String lastRefresh,
		@JsonProperty("playlist_name") String name,
		@JsonProperty("playlist_subscribed") Boolean subscribed,
		@JsonProperty("playlist_sort_order") String sortOrder,
		@JsonProperty("playlist_thumbnail") String thumbnail,
		@JsonProperty("playlist_type") String type,
		@JsonProperty("_index") String index,
		@JsonProperty("_score") Double score) {

}
