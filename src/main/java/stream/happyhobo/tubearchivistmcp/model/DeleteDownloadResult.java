package stream.happyhobo.tubearchivistmcp.model;

/**
 * Result of removing one item from the download queue.
 */
public record DeleteDownloadResult(boolean deleted, String videoId) {

}
