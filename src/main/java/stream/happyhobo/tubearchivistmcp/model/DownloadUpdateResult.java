package stream.happyhobo.tubearchivistmcp.model;

import stream.happyhobo.tubearchivistmcp.api.ApiDownloadUpdate;

/**
 * Result of changing one download queue item's status.
 */
public record DownloadUpdateResult(String videoId, String status) {

	public static DownloadUpdateResult from(String videoId, ApiDownloadUpdate update) {
		return new DownloadUpdateResult(videoId, (update != null) ? update.status() : null);
	}

}
