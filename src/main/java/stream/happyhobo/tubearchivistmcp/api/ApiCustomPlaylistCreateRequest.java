package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Request body for POST /api/playlist/custom/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiCustomPlaylistCreateRequest(@JsonProperty("playlist_name") String playlistName) {

}
