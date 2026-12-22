package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Response returned when an async task is started.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiAsyncTask(
		String message,
		@JsonProperty("task_id") String taskId,
		String status,
		String filename) {

}
