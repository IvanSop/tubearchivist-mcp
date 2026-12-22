package stream.happyhobo.tubearchivistmcp.model;

import java.util.List;

import stream.happyhobo.tubearchivistmcp.api.ApiBiggestChannelItem;
import stream.happyhobo.tubearchivistmcp.api.ApiChannelStats;
import stream.happyhobo.tubearchivistmcp.api.ApiDownloadHistItem;
import stream.happyhobo.tubearchivistmcp.api.ApiDownloadStats;
import stream.happyhobo.tubearchivistmcp.api.ApiPlaylistStats;
import stream.happyhobo.tubearchivistmcp.api.ApiVideoStats;
import stream.happyhobo.tubearchivistmcp.api.ApiVideoStatsItem;
import stream.happyhobo.tubearchivistmcp.api.ApiWatchItemStats;
import stream.happyhobo.tubearchivistmcp.api.ApiWatchStats;
import stream.happyhobo.tubearchivistmcp.api.ApiWatchTotalStats;

/**
 * Response of one stats endpoint. The concrete record matches the metric.
 */
public sealed interface StatsResponse
		permits StatsResponse.ChannelStats, StatsResponse.PlaylistStats, StatsResponse.DownloadStats,
		StatsResponse.VideoStats, StatsResponse.WatchStats, StatsResponse.DownloadHistory,
		StatsResponse.BiggestChannels {

	record ChannelStats(Integer docCount, Integer activeTrue, Integer activeFalse, Integer subscribedTrue,
			Integer subscribedFalse) implements StatsResponse {

		public static ChannelStats from(ApiChannelStats stats) {
			return new ChannelStats(stats.docCount(), stats.activeTrue(), stats.activeFalse(),
					stats.subscribedTrue(), stats.subscribedFalse());
		}

	}

	record PlaylistStats(Integer docCount, Integer activeTrue, Integer activeFalse, Integer subscribedTrue,
			Integer subscribedFalse) implements StatsResponse {

		public static PlaylistStats from(ApiPlaylistStats stats) {
			return new PlaylistStats(stats.docCount(), stats.activeTrue(), stats.activeFalse(),
					stats.subscribedTrue(), stats.subscribedFalse());
		}

	}

	record DownloadStats(Integer pending, Integer ignore, Integer pendingVideos, Integer pendingShorts,
			Integer pendingStreams) implements StatsResponse {

		public static DownloadStats from(ApiDownloadStats stats) {
			return new DownloadStats(stats.pending(), stats.ignore(), stats.pendingVideos(),
					stats.pendingShorts(), stats.pendingStreams());
		}

	}

	record VideoStats(Integer docCount, Long mediaSize, Long duration, String durationStr,
			VideoStatsItem typeVideos, VideoStatsItem typeShorts, VideoStatsItem typeStreams,
			VideoStatsItem activeTrue, VideoStatsItem activeFalse) implements StatsResponse {

		public static VideoStats from(ApiVideoStats stats) {
			return new VideoStats(
					stats.docCount(),
					stats.mediaSize(),
					stats.duration(),
					stats.durationStr(),
					VideoStatsItem.from(stats.typeVideos()),
					VideoStatsItem.from(stats.typeShorts()),
					VideoStatsItem.from(stats.typeStreams()),
					VideoStatsItem.from(stats.activeTrue()),
					VideoStatsItem.from(stats.activeFalse()));
		}

	}

	record VideoStatsItem(Integer docCount, Long mediaSize, Long duration, String durationStr) {

		static VideoStatsItem from(ApiVideoStatsItem stats) {
			if (stats == null) {
				return null;
			}
			return new VideoStatsItem(stats.docCount(), stats.mediaSize(), stats.duration(), stats.durationStr());
		}

	}

	record WatchStats(WatchTotalStats total, WatchItemStats watched, WatchItemStats unwatched)
			implements StatsResponse {

		public static WatchStats from(ApiWatchStats stats) {
			return new WatchStats(
					WatchTotalStats.from(stats.total()),
					WatchItemStats.from(stats.watched()),
					WatchItemStats.from(stats.unwatched()));
		}

	}

	record WatchTotalStats(Long duration, String durationStr, Integer items) {

		static WatchTotalStats from(ApiWatchTotalStats stats) {
			if (stats == null) {
				return null;
			}
			return new WatchTotalStats(stats.duration(), stats.durationStr(), stats.items());
		}

	}

	record WatchItemStats(Long duration, String durationStr, Double progress, Integer items) {

		static WatchItemStats from(ApiWatchItemStats stats) {
			if (stats == null) {
				return null;
			}
			return new WatchItemStats(stats.duration(), stats.durationStr(), stats.progress(), stats.items());
		}

	}

	record DownloadHistory(List<DownloadHistoryItem> items) implements StatsResponse {

		public static DownloadHistory from(ApiDownloadHistItem[] items) {
			List<DownloadHistoryItem> history = (items == null) ? List.of()
					: java.util.Arrays.stream(items)
						.map((item) -> new DownloadHistoryItem(item.date(), item.count(), item.mediaSize()))
						.toList();
			return new DownloadHistory(history);
		}

	}

	record DownloadHistoryItem(String date, Integer count, Long mediaSize) {
	}

	record BiggestChannels(List<BiggestChannel> channels) implements StatsResponse {

		public static BiggestChannels from(ApiBiggestChannelItem[] items) {
			List<BiggestChannel> channels = (items == null) ? List.of()
					: java.util.Arrays.stream(items)
						.map((item) -> new BiggestChannel(item.id(), item.name(), item.docCount(),
								item.duration(), item.durationStr(), item.mediaSize()))
						.toList();
			return new BiggestChannels(channels);
		}

	}

	record BiggestChannel(String channelId, String channelName, Integer docCount, Long duration, String durationStr,
			Long mediaSize) {
	}

}
