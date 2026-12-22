package stream.happyhobo.tubearchivistmcp.model;

import stream.happyhobo.tubearchivistmcp.api.ApiDownloadItem;

/**
 * One item in the download queue.
 */
public record DownloadQueueItem(
		String videoId,
		String title,
		String channelId,
		String channelName,
		Boolean channelIndexed,
		String duration,
		String published,
		String status,
		Long timestamp,
		String message,
		String videoType,
		Boolean autoStart) {

	public static DownloadQueueItem from(ApiDownloadItem item) {
		return new DownloadQueueItem(
				item.youtubeId(),
				item.title(),
				item.channelId(),
				item.channelName(),
				item.channelIndexed(),
				item.duration(),
				item.published(),
				item.status(),
				item.timestamp(),
				item.message(),
				item.videoType(),
				item.autoStart());
	}

}
