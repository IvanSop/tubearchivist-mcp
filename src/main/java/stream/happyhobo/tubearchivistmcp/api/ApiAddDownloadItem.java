package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * One video to add to the download queue.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiAddDownloadItem(
		@JsonProperty("youtube_id") String youtubeId,
		String status) {

}
