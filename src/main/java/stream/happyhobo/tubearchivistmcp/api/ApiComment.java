package stream.happyhobo.tubearchivistmcp.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Video comment with nested reply threads.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiComment(
		@JsonProperty("comment_author") String author,
		@JsonProperty("comment_author_id") String authorId,
		@JsonProperty("comment_author_is_uploader") Boolean authorIsUploader,
		@JsonProperty("comment_author_thumbnail") String authorThumbnail,
		@JsonProperty("comment_id") String commentId,
		@JsonProperty("comment_is_favorited") Boolean favorited,
		@JsonProperty("comment_likecount") Long likeCount,
		@JsonProperty("comment_parent") String parent,
		@JsonProperty("comment_text") String text,
		@JsonProperty("comment_time_text") String timeText,
		@JsonProperty("comment_timestamp") Long timestamp,
		@JsonProperty("comment_replies") List<ApiComment> replies) {

}
