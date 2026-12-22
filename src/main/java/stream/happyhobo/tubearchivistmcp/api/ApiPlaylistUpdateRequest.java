package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Request body for POST /api/playlist/{playlist_id}/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiPlaylistUpdateRequest(
		@JsonProperty("playlist_subscribed") Boolean playlistSubscribed,
		@JsonProperty("playlist_sort_order") String playlistSortOrder) {

}
