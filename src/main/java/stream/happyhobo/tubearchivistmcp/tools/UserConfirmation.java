package stream.happyhobo.tubearchivistmcp.tools;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import io.modelcontextprotocol.spec.McpSchema.ElicitResult;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.ai.mcp.annotation.context.StructuredElicitResult;

/**
 * Server-side gate for destructive tools.
 *
 * <p>An MCP client that does not support elicitation cannot confirm, so the
 * action is refused (fail closed). Tool annotations such as
 * {@code destructiveHint} are only hints and are not treated as enforcement.
 */
final class UserConfirmation {

	private UserConfirmation() {
	}

	record Confirmation(
			@JsonPropertyDescription("Check to confirm this action. Leave unchecked to cancel.") boolean confirm) {
	}

	static void require(McpSyncRequestContext context, String message) {
		if (!context.elicitEnabled()) {
			throw new IllegalStateException("Action cancelled: this MCP client does not support interactive user "
					+ "confirmation (elicitation), and destructive actions are refused without it. Nothing was changed.");
		}
		StructuredElicitResult<Confirmation> result = context.elicit((spec) -> spec.message(message),
				Confirmation.class);
		if (result.action() != ElicitResult.Action.ACCEPT || result.structuredContent() == null
				|| !result.structuredContent().confirm()) {
			throw new IllegalStateException("Action cancelled: the user did not confirm. Nothing was changed.");
		}
	}

}
