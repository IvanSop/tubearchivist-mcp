package stream.happyhobo.tubearchivistmcp.model;

/**
 * Result of deleting one archived video.
 */
public record DeleteVideoResult(boolean deleted, String videoId, boolean ignored) {

}
