package stream.happyhobo.tubearchivistmcp.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Request body for POST /api/download/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiAddDownloadRequest(List<ApiAddDownloadItem> data) {

}
