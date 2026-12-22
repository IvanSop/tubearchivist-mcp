package stream.happyhobo.tubearchivistmcp.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Response from GET /api/channel/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiChannelList(List<ApiChannel> data, ApiPagination paginate) {

}
