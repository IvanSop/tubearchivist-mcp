package stream.happyhobo.tubearchivistmcp.model;

import stream.happyhobo.tubearchivistmcp.api.ApiSubtitleHit;

/**
 * Full-text subtitle search hit.
 */
public record SubtitleHit(
		String videoId,
		String title,
		String channelId,
		String channelName,
		String language,
		String start,
		String end,
		String line,
		String source,
		Double score) {

	public static SubtitleHit from(ApiSubtitleHit hit) {
		return new SubtitleHit(
				hit.youtubeId(),
				hit.title(),
				hit.channelId(),
				hit.channelName(),
				hit.language(),
				hit.start(),
				hit.end(),
				hit.line(),
				hit.source(),
				hit.score());
	}

}
