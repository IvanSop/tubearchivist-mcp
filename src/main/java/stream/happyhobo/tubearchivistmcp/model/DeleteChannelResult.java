package stream.happyhobo.tubearchivistmcp.model;

/**
 * Result of deleting one channel and its archived videos.
 */
public record DeleteChannelResult(boolean deleted, String channelId, String channelName) {

}
