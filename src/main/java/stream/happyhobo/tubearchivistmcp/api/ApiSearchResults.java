package stream.happyhobo.tubearchivistmcp.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Result groups of GET /api/search/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiSearchResults(
		@JsonProperty("video_results") List<ApiVideo> videoResults,
		@JsonProperty("channel_results") List<ApiChannel> channelResults,
		@JsonProperty("playlist_results") List<ApiPlaylist> playlistResults,
		@JsonProperty("fulltext_results") List<ApiSubtitleHit> fulltextResults) {

}
