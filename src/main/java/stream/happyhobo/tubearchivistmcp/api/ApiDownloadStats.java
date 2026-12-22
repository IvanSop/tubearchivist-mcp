package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Response from GET /api/stats/download/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiDownloadStats(
		Integer pending,
		Integer ignore,
		@JsonProperty("pending_videos") Integer pendingVideos,
		@JsonProperty("pending_shorts") Integer pendingShorts,
		@JsonProperty("pending_streams") Integer pendingStreams) {

}
