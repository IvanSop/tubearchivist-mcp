package stream.happyhobo.tubearchivistmcp.tools;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.stereotype.Component;

import stream.happyhobo.tubearchivistmcp.api.ApiComment;
import stream.happyhobo.tubearchivistmcp.api.ApiVideo;
import stream.happyhobo.tubearchivistmcp.api.ApiVideoList;
import stream.happyhobo.tubearchivistmcp.api.ApiWatchedChange;
import stream.happyhobo.tubearchivistmcp.client.TubeArchivistClient;
import stream.happyhobo.tubearchivistmcp.model.DeleteVideoResult;
import stream.happyhobo.tubearchivistmcp.model.VideoComment;
import stream.happyhobo.tubearchivistmcp.model.VideoDetail;
import stream.happyhobo.tubearchivistmcp.model.VideoListResponse;
import stream.happyhobo.tubearchivistmcp.model.VideoSummary;
import stream.happyhobo.tubearchivistmcp.model.WatchedStateResult;

/**
 * Video metadata lookups.
 */
@Component
public class VideoTools {

	private static final Pattern VIDEO_ID = Pattern.compile("[A-Za-z0-9_-]{1,64}");

	private static final Pattern LIBRARY_ID = Pattern.compile("[A-Za-z0-9_-]{1,128}");

	private static final Set<String> SORTS = Set.of("published", "downloaded", "views", "likes", "duration",
			"mediasize", "width", "height");

	private static final Set<String> ORDERS = Set.of("asc", "desc");

	private static final Set<String> VIDEO_TYPES = Set.of("videos", "streams", "shorts");

	private static final Set<String> WATCH_FILTERS = Set.of("watched", "unwatched", "continue");

	private final TubeArchivistClient client;

	public VideoTools(TubeArchivistClient client) {
		this.client = client;
	}

	@McpTool(
			name = "ta_list_videos",
			title = "List TubeArchivist videos",
			description = "List archived videos with optional filters. Supports filtering by channel, playlist, "
					+ "watch state (watched, unwatched, continue), video type (videos, streams, shorts) and height, "
					+ "sorting by published/downloaded/views/likes/duration/mediasize/width/height, and pagination.",
			annotations = @McpTool.McpAnnotations(
					title = "List TubeArchivist videos",
					readOnlyHint = true,
					destructiveHint = false,
					idempotentHint = true,
					openWorldHint = false))
	public VideoListResponse listVideos(
			@McpToolParam(description = "Filter by channel ID", required = false) String channel,
			@McpToolParam(description = "Filter by playlist ID", required = false) String playlist,
			@McpToolParam(description = "Sort field: published, downloaded, views, likes, duration, mediasize, width or height", required = false)
					String sort,
			@McpToolParam(description = "Sort order: asc or desc", required = false) String order,
			@McpToolParam(description = "Video type: videos, streams or shorts", required = false) String type,
			@McpToolParam(description = "Watch filter: watched, unwatched or continue", required = false) String watch,
			@McpToolParam(description = "Filter by maximum video height", required = false) Integer height,
			@McpToolParam(description = "Page number, starting at 1", required = false) Integer page) {
		Map<String, Object> query = new LinkedHashMap<>();
		if (channel != null && !channel.isBlank()) {
			query.put("channel", channel.strip());
		}
		if (playlist != null && !playlist.isBlank()) {
			query.put("playlist", playlist.strip());
		}
		if (sort != null) {
			query.put("sort", requireOneOf("sort", sort, SORTS));
		}
		if (order != null) {
			query.put("order", requireOneOf("order", order, ORDERS));
		}
		if (type != null) {
			query.put("type", requireOneOf("type", type, VIDEO_TYPES));
		}
		if (watch != null) {
			query.put("watch", requireOneOf("watch", watch, WATCH_FILTERS));
		}
		if (height != null) {
			if (height < 1) {
				throw new IllegalArgumentException("height must be at least 1");
			}
			query.put("height", height);
		}
		if (page != null) {
			if (page < 1) {
				throw new IllegalArgumentException("page must be at least 1");
			}
			query.put("page", page);
		}
		return VideoListResponse.from(this.client.get("/api/video/", query, ApiVideoList.class));
	}

	@McpTool(
			name = "ta_get_video_comments",
			title = "Get TubeArchivist video comments",
			description = "Get all comments for an archived video, including nested reply threads, authors, "
					+ "like counts and timestamps.",
			annotations = @McpTool.McpAnnotations(
					title = "Get TubeArchivist video comments",
					readOnlyHint = true,
					destructiveHint = false,
					idempotentHint = true,
					openWorldHint = false))
	public List<VideoComment> getVideoComments(
			@McpToolParam(description = "YouTube video ID, e.g. 'dQw4w9WgXcQ'", required = true) String videoId) {
		ApiComment[] comments = this.client.get("/api/video/{videoId}/comment/", Map.of(), ApiComment[].class,
				requireVideoId(videoId));
		return (comments == null) ? List.of()
				: java.util.Arrays.stream(comments).map(VideoComment::from).toList();
	}

	@McpTool(
			name = "ta_get_video_similar",
			title = "Get similar TubeArchivist videos",
			description = "Get up to 6 archived videos similar to the given video, matched on title and tags.",
			annotations = @McpTool.McpAnnotations(
					title = "Get similar TubeArchivist videos",
					readOnlyHint = true,
					destructiveHint = false,
					idempotentHint = true,
					openWorldHint = false))
	public List<VideoSummary> getVideoSimilar(
			@McpToolParam(description = "YouTube video ID, e.g. 'dQw4w9WgXcQ'", required = true) String videoId) {
		ApiVideo[] videos = this.client.get("/api/video/{videoId}/similar/", Map.of(), ApiVideo[].class,
				requireVideoId(videoId));
		return (videos == null) ? List.of()
				: java.util.Arrays.stream(videos).map(VideoSummary::from).toList();
	}

	@McpTool(
			name = "ta_get_video",
			title = "Get TubeArchivist video",
			description = "Get metadata for one archived video by its YouTube video ID "
					+ "(the 11-character id in youtube.com/watch?v=...): description, channel, stats, tags, "
					+ "chapters, playlist IDs and playback state.",
			annotations = @McpTool.McpAnnotations(
					title = "Get TubeArchivist video",
					readOnlyHint = true,
					destructiveHint = false,
					idempotentHint = true,
					openWorldHint = false))
	public VideoDetail getVideo(
			@McpToolParam(description = "YouTube video ID, e.g. 'dQw4w9WgXcQ'", required = true) String videoId) {
		ApiVideo video = this.client.get("/api/video/{videoId}/", Map.of(), ApiVideo.class, requireVideoId(videoId));
		return VideoDetail.from(video);
	}

	@McpTool(
			name = "ta_delete_video",
			title = "Delete a TubeArchivist video",
			description = "Permanently delete one video from TubeArchivist, including its media files and metadata. "
					+ "Always requires interactive user confirmation through MCP elicitation; the deletion is refused "
					+ "if the client cannot ask the user or the user does not confirm. Set ignore=true to add the "
					+ "deleted video to the ignore list so it is not downloaded again.",
			annotations = @McpTool.McpAnnotations(
					title = "Delete a TubeArchivist video",
					readOnlyHint = false,
					destructiveHint = true,
					idempotentHint = true,
					openWorldHint = false))
	public DeleteVideoResult deleteVideo(
			McpSyncRequestContext context,
			@McpToolParam(description = "YouTube video ID, e.g. 'dQw4w9WgXcQ'", required = true) String videoId,
			@McpToolParam(description = "Add the deleted video to the ignore list so it is not downloaded again. Default false.", required = false)
					Boolean ignore) {
		String id = requireVideoId(videoId);
		boolean ignored = Boolean.TRUE.equals(ignore);
		String message = "Permanently delete video " + id + " from TubeArchivist, including its media files and "
				+ "metadata? This cannot be undone."
				+ (ignored ? " The video will also be added to the ignore list so it is not downloaded again." : "");
		UserConfirmation.require(context, message);

		Map<String, Object> query = new LinkedHashMap<>();
		if (ignore != null) {
			query.put("ignore", ignore);
		}
		this.client.delete("/api/video/{videoId}/", query, id);

		return new DeleteVideoResult(true, id, ignored);
	}

	@McpTool(
			name = "ta_set_watched",
			title = "Set watched state in TubeArchivist",
			description = "Mark a video, channel or playlist as watched or unwatched in the current user's "
					+ "TubeArchivist watch state. Provide the YouTube video ID or the channel/playlist ID.",
			annotations = @McpTool.McpAnnotations(
					title = "Set watched state in TubeArchivist",
					readOnlyHint = false,
					destructiveHint = false,
					idempotentHint = true,
					openWorldHint = false))
	public WatchedStateResult setWatched(
			@McpToolParam(description = "Video, channel or playlist ID", required = true) String id,
			@McpToolParam(description = "true to mark watched, false to mark unwatched", required = true)
					Boolean watched) {
		if (id == null || !LIBRARY_ID.matcher(id.strip()).matches()) {
			throw new IllegalArgumentException("id must contain letters, digits, '_' or '-'");
		}
		if (watched == null) {
			throw new IllegalArgumentException("watched is required");
		}
		String normalizedId = id.strip();
		ApiWatchedChange response = this.client.post("/api/watched/", Map.of(),
				new ApiWatchedChange(normalizedId, watched), ApiWatchedChange.class);
		return new WatchedStateResult(response.id(), Boolean.TRUE.equals(response.isWatched()));
	}

	private static String requireVideoId(String videoId) {
		if (videoId == null || !VIDEO_ID.matcher(videoId).matches()) {
			throw new IllegalArgumentException("videoId must be a YouTube video ID ([A-Za-z0-9_-])");
		}
		return videoId;
	}

	private static String requireOneOf(String name, String value, Set<String> allowed) {
		String normalized = value.strip().toLowerCase(Locale.ROOT);
		if (!allowed.contains(normalized)) {
			throw new IllegalArgumentException(name + " must be one of " + allowed);
		}
		return normalized;
	}

}
