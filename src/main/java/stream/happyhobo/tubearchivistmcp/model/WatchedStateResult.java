package stream.happyhobo.tubearchivistmcp.model;

/**
 * Result of changing a watched state.
 */
public record WatchedStateResult(String videoId, boolean watched) {

}
