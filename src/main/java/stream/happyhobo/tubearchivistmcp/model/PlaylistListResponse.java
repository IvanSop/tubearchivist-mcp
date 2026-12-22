package stream.happyhobo.tubearchivistmcp.model;

import java.util.List;

import stream.happyhobo.tubearchivistmcp.api.ApiPlaylist;
import stream.happyhobo.tubearchivistmcp.api.ApiPlaylistList;

/**
 * Paginated playlist list.
 */
public record PlaylistListResponse(List<PlaylistSummary> items, Pagination pagination) {

	public static PlaylistListResponse from(ApiPlaylistList list) {
		if (list == null) {
			return new PlaylistListResponse(List.of(), null);
		}
		List<ApiPlaylist> data = (list.data() != null) ? list.data() : List.of();
		return new PlaylistListResponse(data.stream().map(PlaylistSummary::from).toList(),
				Pagination.from(list.paginate()));
	}

}
