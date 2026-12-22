package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Response from GET /api/stats/watch/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiWatchStats(
		ApiWatchTotalStats total,
		ApiWatchItemStats unwatched,
		ApiWatchItemStats watched) {

}
