package stream.happyhobo.tubearchivistmcp.model;

/**
 * Result of deleting one playlist.
 */
public record DeletePlaylistResult(boolean deleted, String playlistId, String playlistName, boolean deleteVideos) {

}
