package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Video statistics.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiStats(
		@JsonProperty("like_count") Long likeCount,
		@JsonProperty("average_rating") Double averageRating,
		@JsonProperty("view_count") Long viewCount,
		@JsonProperty("dislike_count") Long dislikeCount) {

}
