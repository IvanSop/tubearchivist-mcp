package stream.happyhobo.tubearchivistmcp.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Request body for POST /api/playlist/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiPlaylistSubscriptionRequest(List<ApiPlaylistSubscriptionItem> data) {

}
