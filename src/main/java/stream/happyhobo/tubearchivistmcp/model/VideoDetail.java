package stream.happyhobo.tubearchivistmcp.model;

import java.util.List;

import stream.happyhobo.tubearchivistmcp.api.ApiChapter;
import stream.happyhobo.tubearchivistmcp.api.ApiChannel;
import stream.happyhobo.tubearchivistmcp.api.ApiPlayer;
import stream.happyhobo.tubearchivistmcp.api.ApiStats;
import stream.happyhobo.tubearchivistmcp.api.ApiVideo;

/**
 * Detailed video metadata for a single-video get.
 */
public record VideoDetail(
		String videoId,
		String title,
		String channelId,
		String channelName,
		String description,
		String published,
		Long downloadedAt,
		String videoType,
		Boolean active,
		Integer durationSeconds,
		String durationText,
		Boolean watched,
		Double progressPercent,
		Double positionSeconds,
		Long viewCount,
		Long likeCount,
		Long dislikeCount,
		Long commentCount,
		List<String> tags,
		List<String> categories,
		List<String> playlistIds,
		List<Chapter> chapters) {

	public static VideoDetail from(ApiVideo video) {
		ApiChannel channel = video.channel();
		ApiPlayer player = video.player();
		ApiStats stats = video.stats();
		List<Chapter> chapters = (video.chapters() == null) ? List.of()
				: video.chapters().stream().map(Chapter::from).toList();
		return new VideoDetail(
				video.youtubeId(),
				video.title(),
				(channel != null) ? channel.channelId() : null,
				(channel != null) ? channel.name() : null,
				video.description(),
				video.published(),
				video.dateDownloaded(),
				video.videoType(),
				video.active(),
				(player != null) ? player.duration() : null,
				(player != null) ? player.durationStr() : null,
				(player != null) ? player.watched() : null,
				(player != null) ? player.progress() : null,
				(player != null) ? player.position() : null,
				(stats != null) ? stats.viewCount() : null,
				(stats != null) ? stats.likeCount() : null,
				(stats != null) ? stats.dislikeCount() : null,
				video.commentCount(),
				(video.tags() != null) ? video.tags() : List.of(),
				(video.category() != null) ? video.category() : List.of(),
				(video.playlist() != null) ? video.playlist() : List.of(),
				chapters);
	}

	public record Chapter(Integer startSeconds, Integer endSeconds, String text) {

		static Chapter from(ApiChapter chapter) {
			return new Chapter(
					chapter.startTime(),
					chapter.endTime(),
					chapter.text());
		}

	}

}
