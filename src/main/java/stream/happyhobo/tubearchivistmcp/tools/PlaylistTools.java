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

import stream.happyhobo.tubearchivistmcp.api.ApiPlaylist;
import stream.happyhobo.tubearchivistmcp.api.ApiAsyncTask;
import stream.happyhobo.tubearchivistmcp.api.ApiCustomPlaylistCreateRequest;
import stream.happyhobo.tubearchivistmcp.api.ApiPlaylistList;
import stream.happyhobo.tubearchivistmcp.api.ApiPlaylistCustomModifyRequest;
import stream.happyhobo.tubearchivistmcp.api.ApiPlaylistSubscriptionItem;
import stream.happyhobo.tubearchivistmcp.api.ApiPlaylistSubscriptionRequest;
import stream.happyhobo.tubearchivistmcp.api.ApiPlaylistUpdateRequest;
import stream.happyhobo.tubearchivistmcp.client.TubeArchivistClient;
import stream.happyhobo.tubearchivistmcp.model.AsyncTaskResult;
import stream.happyhobo.tubearchivistmcp.model.DeletePlaylistResult;
import stream.happyhobo.tubearchivistmcp.model.PlaylistDetail;
import stream.happyhobo.tubearchivistmcp.model.PlaylistListResponse;

/**
 * Playlist lookups.
 */
@Component
public class PlaylistTools {

	private static final Pattern ID = Pattern.compile("[A-Za-z0-9_-]{1,128}");

	private static final Set<String> TYPES = Set.of("regular", "custom");

	private static final Set<String> SORT_ORDERS = Set.of("top", "bottom");

	private static final Set<String> ACTIONS = Set.of("create", "remove", "up", "down", "top", "bottom");

	private final TubeArchivistClient client;

	public PlaylistTools(TubeArchivistClient client) {
		this.client = client;
	}

	@McpTool(
			name = "ta_list_playlists",
			title = "List TubeArchivist playlists",
			description = "List archived playlists with optional filters: channel ID, subscribed boolean, "
					+ "type (regular or custom), and page.",
			annotations = @McpTool.McpAnnotations(
					title = "List TubeArchivist playlists",
					readOnlyHint = true,
					destructiveHint = false,
					idempotentHint = true,
					openWorldHint = false))
	public PlaylistListResponse listPlaylists(
			@McpToolParam(description = "Filter by channel ID", required = false) String channel,
			@McpToolParam(description = "Filter by subscribed state", required = false) Boolean subscribed,
			@McpToolParam(description = "Playlist type: regular or custom", required = false) String type,
			@McpToolParam(description = "Page number, starting at 1", required = false) Integer page) {
		Map<String, Object> query = new LinkedHashMap<>();
		if (channel != null && !channel.isBlank()) {
			query.put("channel", channel.strip());
		}
		if (subscribed != null) {
			query.put("subscribed", subscribed);
		}
		if (type != null) {
			String normalized = type.strip().toLowerCase(Locale.ROOT);
			if (!TYPES.contains(normalized)) {
				throw new IllegalArgumentException("type must be one of " + TYPES);
			}
			query.put("type", normalized);
		}
		if (page != null) {
			if (page < 1) {
				throw new IllegalArgumentException("page must be at least 1");
			}
			query.put("page", page);
		}
		return PlaylistListResponse.from(this.client.get("/api/playlist/", query, ApiPlaylistList.class));
	}

	@McpTool(
			name = "ta_get_playlist",
			title = "Get a TubeArchivist playlist",
			description = "Get one playlist with its metadata and entries (video IDs, titles, uploaders, index "
					+ "and downloaded state).",
			annotations = @McpTool.McpAnnotations(
					title = "Get a TubeArchivist playlist",
					readOnlyHint = true,
					destructiveHint = false,
					idempotentHint = true,
					openWorldHint = false))
	public PlaylistDetail getPlaylist(
			@McpToolParam(description = "Playlist ID", required = true) String playlistId) {
		String id = requirePlaylistId(playlistId);
		ApiPlaylist playlist = this.client.get("/api/playlist/{playlistId}/", Map.of(), ApiPlaylist.class,
				id);
		return PlaylistDetail.from(playlist);
	}

	@McpTool(
			name = "ta_subscribe_playlists",
			title = "Subscribe to TubeArchivist playlists",
			description = "Subscribe to one or more playlists. TubeArchivist queues an async subscription task and "
					+ "returns its task ID. Requires an admin TubeArchivist API token.",
			annotations = @McpTool.McpAnnotations(
					title = "Subscribe to TubeArchivist playlists",
					readOnlyHint = false,
					destructiveHint = false,
					idempotentHint = false,
					openWorldHint = false))
	public AsyncTaskResult subscribePlaylists(
			@McpToolParam(description = "Playlist IDs to subscribe to", required = true) List<String> playlistIds) {
		if (playlistIds == null || playlistIds.isEmpty()) {
			throw new IllegalArgumentException("playlistIds must contain at least one playlist ID");
		}
		List<ApiPlaylistSubscriptionItem> items = playlistIds.stream()
			.map((playlistId) -> new ApiPlaylistSubscriptionItem(requirePlaylistId(playlistId), true))
			.toList();
		ApiAsyncTask task = this.client.post("/api/playlist/", Map.of(),
				new ApiPlaylistSubscriptionRequest(items), ApiAsyncTask.class);
		return AsyncTaskResult.from(task);
	}

	@McpTool(
			name = "ta_update_playlist",
			title = "Update a TubeArchivist playlist",
			description = "Update a non-custom playlist's subscription state and/or sort order (top or bottom). "
					+ "Provide at least one field. Requires an admin TubeArchivist API token.",
			annotations = @McpTool.McpAnnotations(
					title = "Update a TubeArchivist playlist",
					readOnlyHint = false,
					destructiveHint = false,
					idempotentHint = false,
					openWorldHint = false))
	public PlaylistDetail updatePlaylist(
			@McpToolParam(description = "Playlist ID", required = true) String playlistId,
			@McpToolParam(description = "Set subscription state", required = false) Boolean subscribed,
			@McpToolParam(description = "Sort order: top or bottom", required = false) String sortOrder) {
		String id = requirePlaylistId(playlistId);
		String normalizedSort = (sortOrder == null) ? null
				: sortOrder.strip().toLowerCase(Locale.ROOT);
		if (normalizedSort != null && !SORT_ORDERS.contains(normalizedSort)) {
			throw new IllegalArgumentException("sortOrder must be one of " + SORT_ORDERS);
		}
		if (subscribed == null && normalizedSort == null) {
			throw new IllegalArgumentException("provide playlist subscribed and/or sortOrder");
		}
		ApiPlaylist playlist = this.client.post("/api/playlist/{playlistId}/", Map.of(),
				new ApiPlaylistUpdateRequest(subscribed, normalizedSort), ApiPlaylist.class, id);
		return PlaylistDetail.from(playlist);
	}

	@McpTool(
			name = "ta_create_custom_playlist",
			title = "Create a custom TubeArchivist playlist",
			description = "Create a new empty custom playlist. Requires an admin TubeArchivist API token.",
			annotations = @McpTool.McpAnnotations(
					title = "Create a custom TubeArchivist playlist",
					readOnlyHint = false,
					destructiveHint = false,
					idempotentHint = false,
					openWorldHint = false))
	public PlaylistDetail createCustomPlaylist(
			@McpToolParam(description = "Name of the new custom playlist", required = true) String playlistName) {
		if (playlistName == null || playlistName.isBlank()) {
			throw new IllegalArgumentException("playlistName must not be blank");
		}
		ApiPlaylist playlist = this.client.post("/api/playlist/custom/", Map.of(),
				new ApiCustomPlaylistCreateRequest(playlistName.strip()), ApiPlaylist.class);
		return PlaylistDetail.from(playlist);
	}

	@McpTool(
			name = "ta_modify_custom_playlist",
			title = "Modify a custom TubeArchivist playlist",
			description = "Modify a custom playlist: action create adds videoId to the playlist; remove removes it; "
					+ "up/down/top/bottom reorder it. videoId is still required for every action and must identify a "
					+ "video in the archived playlist. Requires an admin TubeArchivist API token.",
			annotations = @McpTool.McpAnnotations(
					title = "Modify a custom TubeArchivist playlist",
					readOnlyHint = false,
					destructiveHint = false,
					idempotentHint = false,
					openWorldHint = false))
	public PlaylistDetail modifyCustomPlaylist(
			@McpToolParam(description = "Playlist ID", required = true) String playlistId,
			@McpToolParam(description = "Action: create, remove, up, down, top or bottom", required = true)
					String action,
			@McpToolParam(description = "YouTube video ID", required = true) String videoId) {
		String id = requirePlaylistId(playlistId);
		if (action == null) {
			throw new IllegalArgumentException("action must be one of " + ACTIONS);
		}
		String normalizedAction = action.strip().toLowerCase(Locale.ROOT);
		if (!ACTIONS.contains(normalizedAction)) {
			throw new IllegalArgumentException("action must be one of " + ACTIONS);
		}
		if (videoId == null || !ID.matcher(videoId).matches()) {
			throw new IllegalArgumentException("videoId must contain letters, digits, '_' or '-'");
		}
		ApiPlaylist playlist = this.client.post("/api/playlist/custom/{playlistId}/", Map.of(),
				new ApiPlaylistCustomModifyRequest(normalizedAction, videoId), ApiPlaylist.class, id);
		return PlaylistDetail.from(playlist);
	}

	@McpTool(
			name = "ta_delete_playlist",
			title = "Delete a TubeArchivist playlist",
			description = "Delete one archived playlist. By default only the playlist metadata is deleted and its "
					+ "videos are kept; set deleteVideos=true to also permanently delete all archived videos in the "
					+ "playlist. Always requires interactive user confirmation through MCP elicitation; refused if "
					+ "the client cannot ask the user or the user does not confirm. Requires an admin TubeArchivist "
					+ "API token.",
			annotations = @McpTool.McpAnnotations(
					title = "Delete a TubeArchivist playlist",
					readOnlyHint = false,
					destructiveHint = true,
					idempotentHint = true,
					openWorldHint = false))
	public DeletePlaylistResult deletePlaylist(
			McpSyncRequestContext context,
			@McpToolParam(description = "Playlist ID", required = true) String playlistId,
			@McpToolParam(description = "Also permanently delete all archived videos in the playlist. Default false.", required = false)
					Boolean deleteVideos) {
		String id = requirePlaylistId(playlistId);
		ApiPlaylist playlist = this.client.get("/api/playlist/{playlistId}/", Map.of(), ApiPlaylist.class,
				id);
		String name = playlist.name();
		boolean deleteVids = Boolean.TRUE.equals(deleteVideos);
		String message = deleteVids
				? "Permanently delete playlist \"" + ((name != null) ? name : "(unknown)") + "\" (" + id
						+ ") AND all its archived videos? This cannot be undone."
				: "Delete playlist \"" + ((name != null) ? name : "(unknown)") + "\" (" + id
						+ ") from TubeArchivist? Its archived videos will be kept.";
		UserConfirmation.require(context, message);
		Map<String, Object> query = new LinkedHashMap<>();
		if (deleteVideos != null) {
			query.put("delete_videos", deleteVideos);
		}
		this.client.delete("/api/playlist/{playlistId}/", query, id);
		return new DeletePlaylistResult(true, id, name, deleteVids);
	}

	private static String requirePlaylistId(String playlistId) {
		if (playlistId == null || !ID.matcher(playlistId).matches()) {
			throw new IllegalArgumentException("playlistId must contain letters, digits, '_' or '-'");
		}
		return playlistId;
	}

}
