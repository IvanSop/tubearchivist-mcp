package stream.happyhobo.tubearchivistmcp.config;

import jakarta.validation.constraints.NotBlank;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Profile;
import org.springframework.validation.annotation.Validated;

/**
 * Inbound authorization for the MCP endpoint.
 *
 * <p>This token protects this server from MCP clients. It is unrelated to the
 * TubeArchivist API token, which this server sends upstream.
 */
@Profile("!stdio")
@Validated
@ConfigurationProperties(prefix = "mcp.auth")
public record McpAuthProperties(
		@NotBlank(message = "mcp.auth.token is required (set MCP_AUTH_TOKEN)") String token) {

}
