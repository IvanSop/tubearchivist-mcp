package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Entry inside a playlist.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiPlaylistEntry(
		@JsonProperty("youtube_id") String youtubeId,
		String title,
		String uploader,
		Integer idx,
		Boolean downloaded) {

}
