package stream.happyhobo.tubearchivistmcp.model;

import java.util.List;

import stream.happyhobo.tubearchivistmcp.api.ApiComment;

/**
 * Comment with nested reply threads.
 */
public record VideoComment(
		String commentId,
		String author,
		String authorId,
		Boolean authorIsUploader,
		String text,
		Long likeCount,
		String timeText,
		Long timestamp,
		String parent,
		List<VideoComment> replies) {

	public static VideoComment from(ApiComment comment) {
		List<VideoComment> replies = (comment.replies() == null) ? List.of()
				: comment.replies().stream().map(VideoComment::from).toList();
		return new VideoComment(
				comment.commentId(),
				comment.author(),
				comment.authorId(),
				comment.authorIsUploader(),
				comment.text(),
				comment.likeCount(),
				comment.timeText(),
				comment.timestamp(),
				comment.parent(),
				replies);
	}

}
