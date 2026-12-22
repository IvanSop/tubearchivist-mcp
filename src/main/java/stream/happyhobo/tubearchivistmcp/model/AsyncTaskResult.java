package stream.happyhobo.tubearchivistmcp.model;

import stream.happyhobo.tubearchivistmcp.api.ApiAsyncTask;

/**
 * Result of starting an asynchronous TubeArchivist task.
 */
public record AsyncTaskResult(String message, String taskId, String status) {

	public static AsyncTaskResult from(ApiAsyncTask task) {
		if (task == null) {
			return new AsyncTaskResult(null, null, null);
		}
		return new AsyncTaskResult(
				task.message(),
				task.taskId(),
				task.status());
	}

}
