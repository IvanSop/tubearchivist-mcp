package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Request and echoed response for POST /api/watched/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiWatchedChange(String id, @JsonProperty("is_watched") Boolean isWatched) {

}
