package stream.happyhobo.tubearchivistmcp.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Response from GET /api/download/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiDownloadList(List<ApiDownloadItem> data, ApiPagination paginate) {

}
