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

import stream.happyhobo.tubearchivistmcp.api.ApiChannel;
import stream.happyhobo.tubearchivistmcp.api.ApiChannelList;
import stream.happyhobo.tubearchivistmcp.api.ApiChannelOverwrite;
import stream.happyhobo.tubearchivistmcp.api.ApiChannelSubscriptionItem;
import stream.happyhobo.tubearchivistmcp.api.ApiChannelSubscriptionRequest;
import stream.happyhobo.tubearchivistmcp.api.ApiChannelUpdate;
import stream.happyhobo.tubearchivistmcp.client.TubeArchivistClient;
import stream.happyhobo.tubearchivistmcp.model.ChannelDetail;
import stream.happyhobo.tubearchivistmcp.model.ChannelListResponse;
import stream.happyhobo.tubearchivistmcp.model.ChannelSubscriptionResult;
import stream.happyhobo.tubearchivistmcp.model.DeleteChannelResult;

/**
 * Channel lookups.
 */
@Component
public class ChannelTools {

	private static final Pattern ID = Pattern.compile("[A-Za-z0-9_-]{1,128}");

	private static final Set<String> FILTERS = Set.of("subscribed", "unsubscribed");

	private final TubeArchivistClient client;

	public ChannelTools(TubeArchivistClient client) {
		this.client = client;
	}

	@McpTool(
			name = "ta_list_channels",
			title = "List TubeArchivist channels",
			description = "List archived channels, optionally filtered by subscription state (subscribed or unsubscribed), with pagination.",
			annotations = @McpTool.McpAnnotations(
					title = "List TubeArchivist channels",
					readOnlyHint = true,
					destructiveHint = false,
					idempotentHint = true,
					openWorldHint = false))
	public ChannelListResponse listChannels(
			@McpToolParam(description = "Filter: subscribed or unsubscribed", required = false) String filter,
			@McpToolParam(description = "Page number, starting at 1", required = false) Integer page) {
		Map<String, Object> query = new LinkedHashMap<>();
		if (filter != null) {
			query.put("filter", requireOneOf("filter", filter, FILTERS));
		}
		if (page != null) {
			if (page < 1) {
				throw new IllegalArgumentException("page must be at least 1");
			}
			query.put("page", page);
		}
		return ChannelListResponse.from(this.client.get("/api/channel/", query, ApiChannelList.class));
	}

	@McpTool(
			name = "ta_get_channel",
			title = "Get a TubeArchivist channel",
			description = "Get full metadata for one archived channel: name, description, subscriber count, "
					+ "subscription state, tags, tabs and per-channel overwrites.",
			annotations = @McpTool.McpAnnotations(
					title = "Get a TubeArchivist channel",
					readOnlyHint = true,
					destructiveHint = false,
					idempotentHint = true,
					openWorldHint = false))
	public ChannelDetail getChannel(
			@McpToolParam(description = "TubeArchivist channel ID, e.g. 'UC123...'", required = true)
					String channelId) {
		ApiChannel channel = this.client.get("/api/channel/{channelId}/", Map.of(), ApiChannel.class,
				requireId(channelId));
		return ChannelDetail.from(channel);
	}

	@McpTool(
			name = "ta_find_channel",
			title = "Find a TubeArchivist channel",
			description = "Resolve a YouTube channel URL, handle or ID to the matching archived channel record. "
					+ "This is a local lookup by channel URL/ID, not a full-text search.",
			annotations = @McpTool.McpAnnotations(
					title = "Find a TubeArchivist channel",
					readOnlyHint = true,
					destructiveHint = false,
					idempotentHint = true,
					openWorldHint = false))
	public ChannelDetail findChannel(
			@McpToolParam(description = "Channel URL, handle or ID to resolve, e.g. 'https://www.youtube.com/@channel'", required = true)
					String q) {
		if (q == null || q.isBlank()) {
			throw new IllegalArgumentException("q must not be blank");
		}
		ApiChannel channel = this.client.get("/api/channel/search/", Map.of("q", q.strip()), ApiChannel.class);
		return ChannelDetail.from(channel);
	}

	@McpTool(
			name = "ta_subscribe_channels",
			title = "Subscribe or unsubscribe TubeArchivist channels",
			description = "Subscribe to or unsubscribe from a list of channels. Subscribing (the default) queues an "
					+ "async subscription task in TubeArchivist; unsubscribing updates the channel state immediately "
					+ "without deleting archived videos. Requires an admin TubeArchivist API token.",
			annotations = @McpTool.McpAnnotations(
					title = "Subscribe or unsubscribe TubeArchivist channels",
					readOnlyHint = false,
					destructiveHint = false,
					idempotentHint = false,
					openWorldHint = false))
	public ChannelSubscriptionResult subscribeChannels(
			@McpToolParam(description = "Channel IDs to subscribe or unsubscribe", required = true)
					List<String> channelIds,
			@McpToolParam(description = "true to subscribe (default), false to unsubscribe", required = false)
					Boolean subscribed) {
		if (channelIds == null || channelIds.isEmpty()) {
			throw new IllegalArgumentException("channelIds must contain at least one channel ID");
		}
		boolean state = (subscribed == null) || subscribed;
		List<ApiChannelSubscriptionItem> items = channelIds.stream()
			.map((channelId) -> new ApiChannelSubscriptionItem(requireId(channelId), state))
			.toList();
		this.client.post("/api/channel/", Map.of(), new ApiChannelSubscriptionRequest(items),
				ApiChannelSubscriptionRequest.class);
		return new ChannelSubscriptionResult(items.stream().map(ApiChannelSubscriptionItem::channelId).toList(), state);
	}

	@McpTool(
			name = "ta_update_channel",
			title = "Update a TubeArchivist channel",
			description = "Update a channel's subscription state and/or per-channel overwrites. Provide at least one "
					+ "field. Overwrite fields set regex/format/size limits for future downloads, e.g. downloadFormat, "
					+ "autodeleteDays, indexPlaylists, integrateSponsorblock and subscription sizes. Requires an admin "
					+ "TubeArchivist API token.",
			annotations = @McpTool.McpAnnotations(
					title = "Update a TubeArchivist channel",
					readOnlyHint = false,
					destructiveHint = false,
					idempotentHint = false,
					openWorldHint = false))
	public ChannelDetail updateChannel(
			@McpToolParam(description = "TubeArchivist channel ID, e.g. 'UC123...'", required = true) String channelId,
			@McpToolParam(description = "Set subscription state", required = false) Boolean subscribed,
			@McpToolParam(description = "Download format, e.g. 'mp4'", required = false) String downloadFormat,
			@McpToolParam(description = "Auto-delete channel videos after this many days", required = false)
					Integer autodeleteDays,
			@McpToolParam(description = "Index playlists of this channel", required = false) Boolean indexPlaylists,
			@McpToolParam(description = "Integrate SponsorBlock for this channel", required = false)
					Boolean integrateSponsorblock,
			@McpToolParam(description = "Max videos per subscription refresh", required = false)
					Integer subscriptionsChannelSize,
			@McpToolParam(description = "Max live streams per subscription refresh", required = false)
					Integer subscriptionsLiveChannelSize,
			@McpToolParam(description = "Max shorts per subscription refresh", required = false)
					Integer subscriptionsShortsChannelSize) {
		String id = requireId(channelId);
		boolean hasOverwrite = downloadFormat != null || autodeleteDays != null || indexPlaylists != null
				|| integrateSponsorblock != null || subscriptionsChannelSize != null
				|| subscriptionsLiveChannelSize != null || subscriptionsShortsChannelSize != null;
		if (subscribed == null && !hasOverwrite) {
			throw new IllegalArgumentException("provide at least one channel field to update");
		}
		ApiChannelOverwrite overwrite = hasOverwrite
				? new ApiChannelOverwrite(downloadFormat, autodeleteDays, indexPlaylists, integrateSponsorblock,
						subscriptionsChannelSize, subscriptionsLiveChannelSize, subscriptionsShortsChannelSize)
				: null;
		this.client.post("/api/channel/{channelId}/", Map.of(), new ApiChannelUpdate(subscribed, overwrite),
				ApiChannelUpdate.class, id);
		ApiChannel channel = this.client.get("/api/channel/{channelId}/", Map.of(), ApiChannel.class, id);
		return ChannelDetail.from(channel);
	}

	@McpTool(
			name = "ta_delete_channel",
			title = "Delete a TubeArchivist channel",
			description = "Permanently delete one archived channel AND all of its archived videos. Always requires "
					+ "interactive user confirmation through MCP elicitation; refused if the client cannot ask the "
					+ "user or the user does not confirm. Requires an admin TubeArchivist API token.",
			annotations = @McpTool.McpAnnotations(
					title = "Delete a TubeArchivist channel",
					readOnlyHint = false,
					destructiveHint = true,
					idempotentHint = true,
					openWorldHint = false))
	public DeleteChannelResult deleteChannel(
			McpSyncRequestContext context,
			@McpToolParam(description = "TubeArchivist channel ID, e.g. 'UC123...'", required = true) String channelId) {
		String id = requireId(channelId);
		ApiChannel channel = this.client.get("/api/channel/{channelId}/", Map.of(), ApiChannel.class, id);
		String name = channel.name();
		UserConfirmation.require(context,
				"Permanently delete channel \"" + ((name != null) ? name : "(unknown)") + "\" (" + id
						+ ") and ALL its archived videos? This cannot be undone.");
		this.client.delete("/api/channel/{channelId}/", Map.of(), id);
		return new DeleteChannelResult(true, id, name);
	}

	private static String requireId(String channelId) {
		if (channelId == null || !ID.matcher(channelId).matches()) {
			throw new IllegalArgumentException("channelId must contain letters, digits, '_' or '-'");
		}
		return channelId;
	}

	private static String requireOneOf(String name, String value, Set<String> allowed) {
		String normalized = value.strip().toLowerCase(Locale.ROOT);
		if (!allowed.contains(normalized)) {
			throw new IllegalArgumentException(name + " must be one of " + allowed);
		}
		return normalized;
	}

}
