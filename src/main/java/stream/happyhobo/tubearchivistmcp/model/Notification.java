package stream.happyhobo.tubearchivistmcp.model;

import java.util.List;

import stream.happyhobo.tubearchivistmcp.api.ApiNotification;

/**
 * In-app notification.
 */
public record Notification(
		String id,
		String title,
		String group,
		String level,
		List<String> messages,
		Double progress,
		Boolean apiStart,
		Boolean apiStop,
		String command) {

	public static Notification from(ApiNotification notification) {
		return new Notification(
				notification.id(),
				notification.title(),
				notification.group(),
				notification.level(),
				(notification.messages() != null) ? notification.messages() : List.of(),
				notification.progress(),
				notification.apiStart(),
				notification.apiStop(),
				notification.command());
	}

}
