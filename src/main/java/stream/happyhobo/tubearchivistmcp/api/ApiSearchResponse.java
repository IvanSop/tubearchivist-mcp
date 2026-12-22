package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Response from GET /api/search/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiSearchResponse(String queryType, ApiSearchResults results) {

}
