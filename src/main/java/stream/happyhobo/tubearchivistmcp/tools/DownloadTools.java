package stream.happyhobo.tubearchivistmcp.tools;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import stream.happyhobo.tubearchivistmcp.api.ApiAddDownloadItem;
import stream.happyhobo.tubearchivistmcp.api.ApiAddDownloadRequest;
import stream.happyhobo.tubearchivistmcp.api.ApiAsyncTask;
import stream.happyhobo.tubearchivistmcp.api.ApiDownloadItem;
import stream.happyhobo.tubearchivistmcp.api.ApiDownloadList;
import stream.happyhobo.tubearchivistmcp.api.ApiDownloadUpdate;
import stream.happyhobo.tubearchivistmcp.client.TubeArchivistClient;
import stream.happyhobo.tubearchivistmcp.model.AsyncTaskResult;
import stream.happyhobo.tubearchivistmcp.model.DeleteDownloadResult;
import stream.happyhobo.tubearchivistmcp.model.DownloadListResponse;
import stream.happyhobo.tubearchivistmcp.model.DownloadQueueItem;
import stream.happyhobo.tubearchivistmcp.model.DownloadUpdateResult;

/**
 * Download queue management.
 */
@Component
public class DownloadTools {

	private static final Pattern VIDEO_ID = Pattern.compile("[A-Za-z0-9_-]{1,64}");

	private static final Set<String> FILTERS = Set.of("pending", "ignore");

	private static final Set<String> VIDEO_TYPES = Set.of("videos", "streams", "shorts");

	private static final Set<String> UPDATE_STATUSES = Set.of("pending", "ignore", "priority");

	private final TubeArchivistClient client;

	public DownloadTools(TubeArchivistClient client) {
		this.client = client;
	}

	@McpTool(
			name = "ta_add_downloads",
			title = "Add videos to the TubeArchivist download queue",
			description = "Add one or more YouTube videos to the TubeArchivist download queue. Accepted values are "
					+ "YouTube video IDs or video URLs. Queueing is asynchronous: a successful response only confirms "
					+ "that the extraction/queue task was started (task_id). It does NOT mean the video was downloaded, "
					+ "or is even visible in the queue yet. Even with autostart=true, downloads can take a long time. "
					+ "Do not poll or wait for download completion after this call; report the task ID and that the "
					+ "item was queued. Set autostart=false to only queue them as pending, flat=true to queue playlist "
					+ "entries individually without creating a playlist, and force=true to re-download videos that "
					+ "are already downloaded.",
			annotations = @McpTool.McpAnnotations(
					title = "Add videos to the TubeArchivist download queue",
					readOnlyHint = false,
					destructiveHint = false,
					idempotentHint = false,
					openWorldHint = false))
	public AsyncTaskResult addDownloads(
			@McpToolParam(description = "YouTube video IDs or URLs to queue, e.g. ['dQw4w9WgXcQ']", required = true)
					List<String> youtubeIds,
			@McpToolParam(description = "Start downloading immediately after queueing. Default true.", required = false)
					Boolean autostart,
			@McpToolParam(description = "Add playlist entries individually without creating a playlist. Default false.", required = false)
					Boolean flat,
			@McpToolParam(description = "Force re-download even if the video is already downloaded. Default false.", required = false)
					Boolean force) {
		if (youtubeIds == null || youtubeIds.isEmpty()) {
			throw new IllegalArgumentException("youtubeIds must contain at least one video ID or URL");
		}
		List<ApiAddDownloadItem> items = youtubeIds.stream().map((youtubeId) -> {
			if (youtubeId == null || youtubeId.isBlank()) {
				throw new IllegalArgumentException("youtubeIds must not contain blank values");
			}
			return new ApiAddDownloadItem(youtubeId.strip(), "pending");
		}).toList();

		Map<String, Object> query = new LinkedHashMap<>();
		query.put("autostart", autostart == null || autostart);
		if (flat != null) {
			query.put("flat", flat);
		}
		if (force != null) {
			query.put("force", force);
		}
		ApiAsyncTask task = this.client.post("/api/download/", query, new ApiAddDownloadRequest(items),
				ApiAsyncTask.class);
		return AsyncTaskResult.from(task);
	}

	@McpTool(
			name = "ta_list_downloads",
			title = "List the TubeArchivist download queue",
			description = "List items in the TubeArchivist download queue, optionally filtered by channel, status, "
					+ "video type, error state or search query. Use page to paginate. A video just added with "
					+ "ta_add_downloads may not appear here until its extraction task finishes.",
			annotations = @McpTool.McpAnnotations(
					title = "List the TubeArchivist download queue",
					readOnlyHint = true,
					destructiveHint = false,
					idempotentHint = true,
					openWorldHint = false))
	public DownloadListResponse listDownloads(
			@McpToolParam(description = "Channel ID to filter by", required = false) String channel,
			@McpToolParam(description = "true to show only items with errors, false to exclude them", required = false)
					Boolean error,
			@McpToolParam(description = "Queue status filter: pending or ignore", required = false) String filter,
			@McpToolParam(description = "Page number, starting at 1", required = false) Integer page,
			@McpToolParam(description = "Search query", required = false) String q,
			@McpToolParam(description = "Video type filter: videos, streams or shorts", required = false)
					String vidType) {
		Map<String, Object> query = new LinkedHashMap<>();
		if (channel != null && !channel.isBlank()) {
			query.put("channel", channel.strip());
		}
		if (error != null) {
			query.put("error", error);
		}
		if (filter != null) {
			query.put("filter", requireOneOf("filter", filter, FILTERS));
		}
		if (page != null) {
			if (page < 1) {
				throw new IllegalArgumentException("page must be at least 1");
			}
			query.put("page", page);
		}
		if (q != null && !q.isBlank()) {
			query.put("q", q.strip());
		}
		if (vidType != null) {
			query.put("vid_type", requireOneOf("vidType", vidType, VIDEO_TYPES));
		}
		ApiDownloadList list = this.client.get("/api/download/", query, ApiDownloadList.class);
		return DownloadListResponse.from(list);
	}

	@McpTool(
			name = "ta_get_download",
			title = "Get a TubeArchivist download queue item",
			description = "Get one download queue item by its YouTube video ID, including its queue status and "
					+ "any download error. A video just added with ta_add_downloads may return 404 until its "
					+ "extraction task finishes; do not poll for download completion.",
			annotations = @McpTool.McpAnnotations(
					title = "Get a TubeArchivist download queue item",
					readOnlyHint = true,
					destructiveHint = false,
					idempotentHint = true,
					openWorldHint = false))
	public DownloadQueueItem getDownload(
			@McpToolParam(description = "YouTube video ID, e.g. 'dQw4w9WgXcQ'", required = true) String videoId) {
		ApiDownloadItem item = this.client.get("/api/download/{videoId}/", Map.of(), ApiDownloadItem.class,
				requireVideoId(videoId));
		return DownloadQueueItem.from(item);
	}

	@McpTool(
			name = "ta_update_download_item",
			title = "Update a TubeArchivist download queue item",
			description = "Change the queue status of a video: pending (retry/wait), ignore (skip it), or priority "
					+ "(move it to the top of the queue).",
			annotations = @McpTool.McpAnnotations(
					title = "Update a TubeArchivist download queue item",
					readOnlyHint = false,
					destructiveHint = false,
					idempotentHint = false,
					openWorldHint = false))
	public DownloadUpdateResult updateDownloadItem(
			@McpToolParam(description = "YouTube video ID, e.g. 'dQw4w9WgXcQ'", required = true) String videoId,
			@McpToolParam(description = "New queue status: pending, ignore or priority", required = true) String status) {
		String id = requireVideoId(videoId);
		String newStatus = requireOneOf("status", status, UPDATE_STATUSES);
		ApiDownloadUpdate response = this.client.post("/api/download/{videoId}/", Map.of(),
				new ApiDownloadUpdate(newStatus), ApiDownloadUpdate.class, id);
		return DownloadUpdateResult.from(id, response);
	}

	@McpTool(
			name = "ta_delete_download_item",
			title = "Remove an item from the TubeArchivist download queue",
			description = "Permanently remove one video from the download queue. This does not delete an already "
					+ "downloaded video from the archive.",
			annotations = @McpTool.McpAnnotations(
					title = "Remove an item from the TubeArchivist download queue",
					readOnlyHint = false,
					destructiveHint = true,
					idempotentHint = true,
					openWorldHint = false))
	public DeleteDownloadResult deleteDownloadItem(
			@McpToolParam(description = "YouTube video ID, e.g. 'dQw4w9WgXcQ'", required = true) String videoId) {
		String id = requireVideoId(videoId);
		this.client.delete("/api/download/{videoId}/", Map.of(), id);
		return new DeleteDownloadResult(true, id);
	}

	private static String requireVideoId(String videoId) {
		if (videoId == null || !VIDEO_ID.matcher(videoId).matches()) {
			throw new IllegalArgumentException("videoId must be a YouTube video ID ([A-Za-z0-9_-])");
		}
		return videoId;
	}

	private static String requireOneOf(String name, String value, Set<String> allowed) {
		if (value == null) {
			throw new IllegalArgumentException(name + " must be one of " + allowed);
		}
		String normalized = value.strip().toLowerCase(Locale.ROOT);
		if (!allowed.contains(normalized)) {
			throw new IllegalArgumentException(name + " must be one of " + allowed);
		}
		return normalized;
	}

}
