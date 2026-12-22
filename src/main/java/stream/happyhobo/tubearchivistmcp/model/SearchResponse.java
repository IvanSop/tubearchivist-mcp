package stream.happyhobo.tubearchivistmcp.model;

import java.util.List;
import java.util.function.Function;

import stream.happyhobo.tubearchivistmcp.api.ApiSearchResponse;
import stream.happyhobo.tubearchivistmcp.api.ApiSearchResults;

/**
 * Result grouping returned by TubeArchivist search.
 */
public record SearchResponse(String queryType, Results results) {

	public static SearchResponse from(ApiSearchResponse response) {
		if (response == null) {
			return new SearchResponse(null,
					new Results(List.of(), List.of(), List.of(), List.of()));
		}
		ApiSearchResults results = response.results();
		return new SearchResponse(
				response.queryType(),
				new Results(
						map(results != null ? results.videoResults() : null, VideoSummary::from),
						map(results != null ? results.channelResults() : null, ChannelSummary::from),
						map(results != null ? results.playlistResults() : null, PlaylistSummary::from),
						map(results != null ? results.fulltextResults() : null, SubtitleHit::from)));
	}

	private static <T, R> List<R> map(List<T> source, Function<T, R> mapper) {
		return (source == null) ? List.of() : source.stream().map(mapper).toList();
	}

	public record Results(
			List<VideoSummary> videoResults,
			List<ChannelSummary> channelResults,
			List<PlaylistSummary> playlistResults,
			List<SubtitleHit> fulltextResults) {
	}

}
