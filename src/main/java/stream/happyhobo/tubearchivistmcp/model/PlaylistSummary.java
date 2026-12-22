package stream.happyhobo.tubearchivistmcp.model;

import stream.happyhobo.tubearchivistmcp.api.ApiPlaylist;

/**
 * Compact playlist representation for search results.
 */
public record PlaylistSummary(
		String playlistId,
		String playlistName,
		String channelId,
		String channelName,
		String description,
		Boolean active,
		Boolean subscribed,
		String type,
		Integer entriesCount) {

	public static PlaylistSummary from(ApiPlaylist playlist) {
		return new PlaylistSummary(
				playlist.playlistId(),
				playlist.name(),
				playlist.channelId(),
				playlist.channelName(),
				playlist.description(),
				playlist.active(),
				playlist.subscribed(),
				playlist.type(),
				(playlist.entries() != null) ? playlist.entries().size() : 0);
	}

}
