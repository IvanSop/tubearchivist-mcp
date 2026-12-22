package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * One item from GET /api/stats/downloadhist/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiDownloadHistItem(
		String date,
		Integer count,
		@JsonProperty("media_size") Long mediaSize) {

}
