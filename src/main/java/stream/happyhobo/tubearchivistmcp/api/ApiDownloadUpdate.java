package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Request and response body for POST /api/download/{video_id}/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiDownloadUpdate(String status) {

}
