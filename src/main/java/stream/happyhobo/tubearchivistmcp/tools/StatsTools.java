package stream.happyhobo.tubearchivistmcp.tools;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import stream.happyhobo.tubearchivistmcp.api.ApiBiggestChannelItem;
import stream.happyhobo.tubearchivistmcp.api.ApiChannelStats;
import stream.happyhobo.tubearchivistmcp.api.ApiDownloadHistItem;
import stream.happyhobo.tubearchivistmcp.api.ApiDownloadStats;
import stream.happyhobo.tubearchivistmcp.api.ApiPlaylistStats;
import stream.happyhobo.tubearchivistmcp.api.ApiVideoStats;
import stream.happyhobo.tubearchivistmcp.api.ApiWatchStats;
import stream.happyhobo.tubearchivistmcp.client.TubeArchivistClient;
import stream.happyhobo.tubearchivistmcp.model.StatsResponse;

/**
 * Archive statistics.
 */
@Component
public class StatsTools {

	private static final Set<String> METRICS = Set.of("channel", "video", "playlist", "download", "downloadhist",
			"watch", "biggestchannels");

	private final TubeArchivistClient client;

	public StatsTools(TubeArchivistClient client) {
		this.client = client;
	}

	@McpTool(
			name = "ta_get_stats",
			title = "Get TubeArchivist statistics",
			description = "Get archive statistics for one metric: channel (channel counts), video (archive size, "
					+ "duration, by type/active state), playlist (playlist counts), download (queue counts), "
					+ "downloadhist (daily download history), watch (watched/unwatched duration and progress) "
					+ "or biggestchannels (largest channels by item count).",
			annotations = @McpTool.McpAnnotations(
					title = "Get TubeArchivist statistics",
					readOnlyHint = true,
					destructiveHint = false,
					idempotentHint = true,
					openWorldHint = false))
	public StatsResponse getStats(
			@McpToolParam(description = "Metric: channel, video, playlist, download, downloadhist, watch or biggestchannels", required = true)
					String metric) {
		if (metric == null) {
			throw new IllegalArgumentException("metric is required");
		}
		String normalized = metric.strip().toLowerCase(Locale.ROOT);
		if (!METRICS.contains(normalized)) {
			throw new IllegalArgumentException("metric must be one of " + METRICS);
		}
		return switch (normalized) {
			case "channel" -> StatsResponse.ChannelStats.from(
					this.client.get("/api/stats/channel/", Map.of(), ApiChannelStats.class));
			case "video" -> StatsResponse.VideoStats.from(
					this.client.get("/api/stats/video/", Map.of(), ApiVideoStats.class));
			case "playlist" -> StatsResponse.PlaylistStats.from(
					this.client.get("/api/stats/playlist/", Map.of(), ApiPlaylistStats.class));
			case "download" -> StatsResponse.DownloadStats.from(
					this.client.get("/api/stats/download/", Map.of(), ApiDownloadStats.class));
			case "downloadhist" -> StatsResponse.DownloadHistory.from(
					this.client.get("/api/stats/downloadhist/", Map.of(), ApiDownloadHistItem[].class));
			case "watch" -> StatsResponse.WatchStats.from(
					this.client.get("/api/stats/watch/", Map.of(), ApiWatchStats.class));
			case "biggestchannels" -> StatsResponse.BiggestChannels.from(
					this.client.get("/api/stats/biggestchannels/", Map.of(), ApiBiggestChannelItem[].class));
			default -> throw new IllegalStateException("Unhandled metric: " + normalized);
		};
	}

}
