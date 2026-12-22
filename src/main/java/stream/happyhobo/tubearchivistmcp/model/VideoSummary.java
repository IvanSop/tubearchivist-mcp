package stream.happyhobo.tubearchivistmcp.model;

import stream.happyhobo.tubearchivistmcp.api.ApiChannel;
import stream.happyhobo.tubearchivistmcp.api.ApiPlayer;
import stream.happyhobo.tubearchivistmcp.api.ApiStats;
import stream.happyhobo.tubearchivistmcp.api.ApiVideo;

/**
 * Compact video representation for search and list results.
 */
public record VideoSummary(
		String videoId,
		String title,
		String channelId,
		String channelName,
		String published,
		Integer durationSeconds,
		String durationText,
		Boolean watched,
		Double progressPercent,
		String videoType,
		Long viewCount) {

	public static VideoSummary from(ApiVideo video) {
		ApiChannel channel = video.channel();
		ApiPlayer player = video.player();
		ApiStats stats = video.stats();
		return new VideoSummary(
				video.youtubeId(),
				video.title(),
				(channel != null) ? channel.channelId() : null,
				(channel != null) ? channel.name() : null,
				video.published(),
				(player != null) ? player.duration() : null,
				(player != null) ? player.durationStr() : null,
				(player != null) ? player.watched() : null,
				(player != null) ? player.progress() : null,
				video.videoType(),
				(stats != null) ? stats.viewCount() : null);
	}

}
