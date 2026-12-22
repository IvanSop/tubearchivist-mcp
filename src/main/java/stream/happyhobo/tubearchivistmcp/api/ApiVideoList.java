package stream.happyhobo.tubearchivistmcp.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Response from GET /api/video/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiVideoList(List<ApiVideo> data, ApiPagination paginate) {

}
