package stream.happyhobo.tubearchivistmcp.api;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Stored result of one Celery task run.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiTaskResult(
		String status,
		String result,
		String traceback,
		@JsonProperty("date_done") String dateDone,
		String name,
		List<Object> args,
		List<String> children,
		Map<String, Object> kwargs,
		String worker,
		Integer retries,
		String queue,
		@JsonProperty("task_id") String taskId) {

}
