package stream.happyhobo.tubearchivistmcp.model;

import java.util.List;

import stream.happyhobo.tubearchivistmcp.api.ApiPlaylist;
import stream.happyhobo.tubearchivistmcp.api.ApiPlaylistEntry;

/**
 * Full playlist metadata with entries.
 */
public record PlaylistDetail(
		String playlistId,
		String playlistName,
		String channelId,
		String channelName,
		String description,
		Boolean active,
		Boolean subscribed,
		String sortOrder,
		String type,
		String thumbnailUrl,
		Integer entriesCount,
		List<PlaylistEntry> entries) {

	public static PlaylistDetail from(ApiPlaylist playlist) {
		List<PlaylistEntry> entries = (playlist.entries() == null) ? List.of()
				: playlist.entries().stream().map(PlaylistEntry::from).toList();
		return new PlaylistDetail(
				playlist.playlistId(),
				playlist.name(),
				playlist.channelId(),
				playlist.channelName(),
				playlist.description(),
				playlist.active(),
				playlist.subscribed(),
				playlist.sortOrder(),
				playlist.type(),
				playlist.thumbnail(),
				entries.size(),
				entries);
	}

	public record PlaylistEntry(String videoId, String title, String uploader, Integer index, Boolean downloaded) {

		static PlaylistEntry from(ApiPlaylistEntry entry) {
			return new PlaylistEntry(
					entry.youtubeId(),
					entry.title(),
					entry.uploader(),
					entry.idx(),
					entry.downloaded());
		}

	}

}
