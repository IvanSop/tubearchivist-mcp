package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Request body for POST /api/playlist/custom/{playlist_id}/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiPlaylistCustomModifyRequest(String action, @JsonProperty("video_id") String videoId) {

}
