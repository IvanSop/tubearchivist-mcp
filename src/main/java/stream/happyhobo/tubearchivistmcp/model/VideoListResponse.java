package stream.happyhobo.tubearchivistmcp.model;

import java.util.List;

import stream.happyhobo.tubearchivistmcp.api.ApiVideo;
import stream.happyhobo.tubearchivistmcp.api.ApiVideoList;

/**
 * Paginated video list.
 */
public record VideoListResponse(List<VideoSummary> items, Pagination pagination) {

	public static VideoListResponse from(ApiVideoList list) {
		if (list == null) {
			return new VideoListResponse(List.of(), null);
		}
		List<ApiVideo> data = (list.data() != null) ? list.data() : List.of();
		return new VideoListResponse(data.stream().map(VideoSummary::from).toList(),
				Pagination.from(list.paginate()));
	}

}
