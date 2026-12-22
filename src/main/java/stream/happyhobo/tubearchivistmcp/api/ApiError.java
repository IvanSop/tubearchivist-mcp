package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Error body returned by TubeArchivist (DRF styles).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiError(String detail, String message, String error) {

	public String bestMessage() {
		for (String candidate : new String[] { this.detail, this.message, this.error }) {
			if (candidate != null && !candidate.isBlank()) {
				return candidate;
			}
		}
		return null;
	}

}
