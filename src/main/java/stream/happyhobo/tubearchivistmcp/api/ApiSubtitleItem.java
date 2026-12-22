package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Subtitle track attached to a video.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiSubtitleItem(
		String ext,
		String lang,
		@JsonProperty("media_url") String mediaUrl,
		String name,
		String source,
		String url) {

}
