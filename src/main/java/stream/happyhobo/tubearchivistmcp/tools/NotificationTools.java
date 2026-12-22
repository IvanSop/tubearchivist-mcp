package stream.happyhobo.tubearchivistmcp.tools;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import stream.happyhobo.tubearchivistmcp.api.ApiNotification;
import stream.happyhobo.tubearchivistmcp.client.TubeArchivistClient;
import stream.happyhobo.tubearchivistmcp.model.Notification;

/**
 * In-app notifications.
 */
@Component
public class NotificationTools {

	private static final Set<String> FILTERS = Set.of("download", "settings", "channel");

	private final TubeArchivistClient client;

	public NotificationTools(TubeArchivistClient client) {
		this.client = client;
	}

	@McpTool(
			name = "ta_list_notifications",
			title = "List TubeArchivist notifications",
			description = "List current in-app TubeArchivist notifications: title, group, level, messages, "
					+ "progress and whether the task can be started/stopped through the API. Optional filter: "
					+ "download, settings or channel.",
			annotations = @McpTool.McpAnnotations(
					title = "List TubeArchivist notifications",
					readOnlyHint = true,
					destructiveHint = false,
					idempotentHint = true,
					openWorldHint = false))
	public List<Notification> listNotifications(
			@McpToolParam(description = "Filter by group: download, settings or channel", required = false)
					String filter) {
		Map<String, Object> query = Map.of();
		if (filter != null) {
			String normalized = filter.strip().toLowerCase(Locale.ROOT);
			if (!FILTERS.contains(normalized)) {
				throw new IllegalArgumentException("filter must be one of " + FILTERS);
			}
			query = Map.of("filter", normalized);
		}
		ApiNotification[] notifications = this.client.get("/api/notification/", query, ApiNotification[].class);
		return (notifications == null) ? List.of()
				: Arrays.stream(notifications).map(Notification::from).toList();
	}

}
