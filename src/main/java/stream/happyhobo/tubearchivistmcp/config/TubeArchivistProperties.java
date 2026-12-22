package stream.happyhobo.tubearchivistmcp.config;

import java.time.Duration;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Connection settings for the TubeArchivist instance this server talks to.
 *
 * <p>The API token is configured here (never supplied by the MCP client) and is sent as
 * {@code Authorization: Token <token>} on every request.
 */
@Validated
@ConfigurationProperties(prefix = "tubearchivist")
public record TubeArchivistProperties(
		@NotBlank(message = "tubearchivist.url is required (set TUBEARCHIVIST_URL)")
		@Pattern(regexp = "https?://.+", message = "tubearchivist.url must start with http:// or https://")
		String url,

		@NotBlank(message = "tubearchivist.token is required (set TUBEARCHIVIST_TOKEN)")
		String token,

		@DefaultValue("5s") Duration connectTimeout,

		@DefaultValue("30s") Duration readTimeout) {

	public TubeArchivistProperties {
		if (url != null) {
			url = url.replaceAll("/+$", "");
		}
	}

}
