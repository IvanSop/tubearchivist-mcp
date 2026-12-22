package stream.happyhobo.tubearchivistmcp.tools;

import java.util.Map;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import stream.happyhobo.tubearchivistmcp.api.ApiSearchResponse;
import stream.happyhobo.tubearchivistmcp.client.TubeArchivistClient;
import stream.happyhobo.tubearchivistmcp.model.SearchResponse;

/**
 * Search across the archive.
 */
@Component
public class SearchTools {

	private final TubeArchivistClient client;

	public SearchTools(TubeArchivistClient client) {
		this.client = client;
	}

	@McpTool(
			name = "ta_search",
			title = "Search TubeArchivist",
			description = "Search the TubeArchivist archive. Returns queryType and compact results grouped as "
					+ "videoResults, channelResults, playlistResults and fulltextResults. Supports TubeArchivist search syntax such as "
					+ "'video:term', 'channel:term', 'playlist:term' and quoted phrases.",
			annotations = @McpTool.McpAnnotations(
					title = "Search TubeArchivist",
					readOnlyHint = true,
					destructiveHint = false,
					idempotentHint = true,
					openWorldHint = false))
	public SearchResponse search(
			@McpToolParam(description = "Search query, e.g. 'spring boot tutorial' or 'channel:tech'", required = true)
					String query) {
		if (query == null || query.isBlank()) {
			throw new IllegalArgumentException("query must not be blank");
		}
		ApiSearchResponse response = this.client.get("/api/search/", Map.of("query", query.strip()),
				ApiSearchResponse.class);
		return SearchResponse.from(response);
	}

}
