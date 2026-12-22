package stream.happyhobo.tubearchivistmcp.model;

import java.util.List;

import stream.happyhobo.tubearchivistmcp.api.ApiPagination;

/**
 * TubeArchivist page metadata attached to list responses.
 */
public record Pagination(
		Integer pageSize,
		Integer pageFrom,
		List<Integer> prevPages,
		Integer currentPage,
		Boolean maxHits,
		String params,
		Integer lastPage,
		List<Integer> nextPages,
		Long totalHits) {

	public static Pagination from(ApiPagination pagination) {
		if (pagination == null) {
			return null;
		}
		return new Pagination(
				pagination.pageSize(),
				pagination.pageFrom(),
				(pagination.prevPages() != null) ? pagination.prevPages() : List.of(),
				pagination.currentPage(),
				pagination.maxHits(),
				pagination.params(),
				pagination.lastPage(),
				(pagination.nextPages() != null) ? pagination.nextPages() : List.of(),
				pagination.totalHits());
	}

}
