package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Media stream description.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiStreamItem(
		Integer bitrate,
		String codec,
		Integer height,
		Integer index,
		String type,
		Integer width) {

}
