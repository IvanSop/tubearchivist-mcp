package stream.happyhobo.tubearchivistmcp.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Response from GET /api/playlist/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiPlaylistList(List<ApiPlaylist> data, ApiPagination paginate) {

}
