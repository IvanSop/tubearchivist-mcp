package stream.happyhobo.tubearchivistmcp.model;

import java.util.List;
import java.util.Map;

import stream.happyhobo.tubearchivistmcp.api.ApiTaskResult;

/**
 * Stored Celery task result.
 */
public record TaskResult(
		String taskId,
		String name,
		String status,
		String result,
		String dateDone,
		List<Object> args,
		Map<String, Object> kwargs,
		List<String> children,
		String worker,
		Integer retries,
		String queue,
		String traceback) {

	public static TaskResult from(ApiTaskResult task) {
		return new TaskResult(
				task.taskId(),
				task.name(),
				task.status(),
				task.result(),
				task.dateDone(),
				(task.args() != null) ? task.args() : List.of(),
				(task.kwargs() != null) ? task.kwargs() : Map.of(),
				(task.children() != null) ? task.children() : List.of(),
				task.worker(),
				task.retries(),
				task.queue(),
				task.traceback());
	}

}
