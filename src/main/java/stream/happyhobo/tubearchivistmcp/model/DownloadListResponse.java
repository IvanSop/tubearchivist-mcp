package stream.happyhobo.tubearchivistmcp.model;

import java.util.List;

import stream.happyhobo.tubearchivistmcp.api.ApiDownloadItem;
import stream.happyhobo.tubearchivistmcp.api.ApiDownloadList;

/**
 * Download queue page.
 */
public record DownloadListResponse(List<DownloadQueueItem> items, Pagination pagination) {

	public static DownloadListResponse from(ApiDownloadList list) {
		if (list == null) {
			return new DownloadListResponse(List.of(), null);
		}
		List<ApiDownloadItem> data = (list.data() != null) ? list.data() : List.of();
		List<DownloadQueueItem> items = data.stream()
			.map(DownloadQueueItem::from)
			.toList();
		return new DownloadListResponse(items, Pagination.from(list.paginate()));
	}

}
