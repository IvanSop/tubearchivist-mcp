package stream.happyhobo.tubearchivistmcp.model;

import java.util.List;

import stream.happyhobo.tubearchivistmcp.api.ApiChannel;
import stream.happyhobo.tubearchivistmcp.api.ApiChannelList;

/**
 * Paginated channel list.
 */
public record ChannelListResponse(List<ChannelSummary> items, Pagination pagination) {

	public static ChannelListResponse from(ApiChannelList list) {
		if (list == null) {
			return new ChannelListResponse(List.of(), null);
		}
		List<ApiChannel> data = (list.data() != null) ? list.data() : List.of();
		return new ChannelListResponse(data.stream().map(ChannelSummary::from).toList(),
				Pagination.from(list.paginate()));
	}

}
