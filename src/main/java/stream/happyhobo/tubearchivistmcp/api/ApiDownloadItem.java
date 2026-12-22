package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * One item in the download queue.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiDownloadItem(
		@JsonProperty("auto_start") Boolean autoStart,
		@JsonProperty("channel_id") String channelId,
		@JsonProperty("channel_indexed") Boolean channelIndexed,
		@JsonProperty("channel_name") String channelName,
		String duration,
		String message,
		String published,
		String status,
		Long timestamp,
		String title,
		@JsonProperty("vid_thumb_url") String thumbUrl,
		@JsonProperty("vid_type") String videoType,
		@JsonProperty("youtube_id") String youtubeId,
		@JsonProperty("_index") String index,
		@JsonProperty("_score") Double score) {

}
