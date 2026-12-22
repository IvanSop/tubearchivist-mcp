package stream.happyhobo.tubearchivistmcp.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Pagination metadata returned with list endpoints.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiPagination(
		@JsonProperty("page_size") Integer pageSize,
		@JsonProperty("page_from") Integer pageFrom,
		@JsonProperty("prev_pages") List<Integer> prevPages,
		@JsonProperty("current_page") Integer currentPage,
		@JsonProperty("max_hits") Boolean maxHits,
		String params,
		@JsonProperty("last_page") Integer lastPage,
		@JsonProperty("next_pages") List<Integer> nextPages,
		@JsonProperty("total_hits") Long totalHits) {

}
