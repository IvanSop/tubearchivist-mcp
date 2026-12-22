package stream.happyhobo.tubearchivistmcp.tools;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import stream.happyhobo.tubearchivistmcp.api.ApiAsyncTask;
import stream.happyhobo.tubearchivistmcp.api.ApiRefreshRequest;
import stream.happyhobo.tubearchivistmcp.api.ApiScheduleRequest;
import stream.happyhobo.tubearchivistmcp.api.ApiTaskControlRequest;
import stream.happyhobo.tubearchivistmcp.api.ApiSchedule;
import stream.happyhobo.tubearchivistmcp.api.ApiTaskResult;
import stream.happyhobo.tubearchivistmcp.client.TubeArchivistClient;
import stream.happyhobo.tubearchivistmcp.model.AsyncTaskResult;
import stream.happyhobo.tubearchivistmcp.model.DeleteScheduleResult;
import stream.happyhobo.tubearchivistmcp.model.Schedule;
import stream.happyhobo.tubearchivistmcp.model.TaskResult;
import stream.happyhobo.tubearchivistmcp.model.TaskControlResult;

/**
 * Stored task results and periodic schedules. The TubeArchivist task endpoints
 * require an admin API token.
 */
@Component
public class TaskTools {

	private static final Pattern TASK_NAME = Pattern.compile("[A-Za-z0-9_-]{1,128}");

	private static final Set<String> TASK_COMMANDS = Set.of("stop", "kill");

	private final TubeArchivistClient client;

	public TaskTools(TubeArchivistClient client) {
		this.client = client;
	}

	@McpTool(
			name = "ta_list_tasks",
			title = "List TubeArchivist task results",
			description = "List the most recent stored Celery task results for all task names: status, result, "
					+ "task ID, run date, arguments, retries, worker, queue and traceback. Requires an admin "
					+ "TubeArchivist API token.",
			annotations = @McpTool.McpAnnotations(
					title = "List TubeArchivist task results",
					readOnlyHint = true,
					destructiveHint = false,
					idempotentHint = true,
					openWorldHint = false))
	public List<TaskResult> listTasks() {
		return mapTasks(this.client.get("/api/task/by-name/", Map.of(), ApiTaskResult[].class));
	}

	@McpTool(
			name = "ta_get_task",
			title = "Get TubeArchivist task results",
			description = "Get stored results for one TubeArchivist task name, for example download_pending, "
					+ "update_subscribed, check_reindex, thumbnail_check or resync_metadata. Requires an admin "
					+ "TubeArchivist API token.",
			annotations = @McpTool.McpAnnotations(
					title = "Get TubeArchivist task results",
					readOnlyHint = true,
					destructiveHint = false,
					idempotentHint = true,
					openWorldHint = false))
	public List<TaskResult> getTask(
			@McpToolParam(description = "Task name, e.g. 'download_pending'", required = true) String taskName) {
		ApiTaskResult[] tasks = this.client.get("/api/task/by-name/{taskName}/", Map.of(),
				ApiTaskResult[].class, requireTaskName(taskName));
		return mapTasks(tasks);
	}

	@McpTool(
			name = "ta_get_schedule",
			title = "Get TubeArchivist task schedules",
			description = "List all periodic task schedules, or with taskName return just that schedule (as a "
					+ "single-element list). Each entry has name, cron schedule, human description, last run and "
					+ "config. Requires an admin TubeArchivist API token.",
			annotations = @McpTool.McpAnnotations(
					title = "Get TubeArchivist task schedules",
					readOnlyHint = true,
					destructiveHint = false,
					idempotentHint = true,
					openWorldHint = false))
	public List<Schedule> getSchedule(
			@McpToolParam(description = "Optional task name to fetch one schedule, e.g. 'download_pending'", required = false)
					String taskName) {
		if (taskName != null && !taskName.isBlank()) {
			ApiSchedule schedule = this.client.get("/api/task/schedule/{taskName}/", Map.of(), ApiSchedule.class,
					requireTaskName(taskName));
			return List.of(Schedule.from(schedule));
		}
		ApiSchedule[] schedules = this.client.get("/api/task/schedule/", Map.of(), ApiSchedule[].class);
		return (schedules == null) ? List.of()
				: Arrays.stream(schedules).map(Schedule::from).toList();
	}

	@McpTool(
			name = "ta_refresh",
			title = "Queue TubeArchivist reindex",
			description = "Queue videos, channels and/or playlists for reindexing (metadata refresh). Provide at least "
					+ "one ID. Returns the async task ID. Requires an admin TubeArchivist API token.",
			annotations = @McpTool.McpAnnotations(
					title = "Queue TubeArchivist reindex",
					readOnlyHint = false,
					destructiveHint = false,
					idempotentHint = false,
					openWorldHint = false))
	public AsyncTaskResult refresh(
			@McpToolParam(description = "Video IDs to reindex", required = false) List<String> videoIds,
			@McpToolParam(description = "Channel IDs to reindex", required = false) List<String> channelIds,
			@McpToolParam(description = "Playlist IDs to reindex", required = false) List<String> playlistIds,
			@McpToolParam(description = "Also extract videos during reindexing", required = false)
					Boolean extractVideos) {
		List<String> videos = cleanIds("videoIds", videoIds);
		List<String> channels = cleanIds("channelIds", channelIds);
		List<String> playlists = cleanIds("playlistIds", playlistIds);
		if (videos == null && channels == null && playlists == null) {
			throw new IllegalArgumentException("provide at least one videoId, channelId or playlistId");
		}
		Map<String, Object> query = new LinkedHashMap<>();
		if (extractVideos != null) {
			query.put("extract_videos", extractVideos);
		}
		ApiAsyncTask task = this.client.post("/api/refresh/", query,
				new ApiRefreshRequest(videos, channels, playlists), ApiAsyncTask.class);
		return AsyncTaskResult.from(task);
	}

	@McpTool(
			name = "ta_run_task",
			title = "Run a TubeArchivist task",
			description = "Start a TubeArchivist background task by name, e.g. download_pending, update_subscribed, "
					+ "check_reindex, thumbnail_check, resync_metadata or run_backup. Some tasks (such as restore_backup) "
					+ "can change or overwrite data; use with care. Returns the async task ID. Requires an admin "
					+ "TubeArchivist API token.",
			annotations = @McpTool.McpAnnotations(
					title = "Run a TubeArchivist task",
					readOnlyHint = false,
					destructiveHint = true,
					idempotentHint = false,
					openWorldHint = false))
	public AsyncTaskResult runTask(
			@McpToolParam(description = "Task name, e.g. 'download_pending'", required = true) String taskName) {
		ApiAsyncTask task = this.client.post("/api/task/by-name/{taskName}/", Map.of(), null,
				ApiAsyncTask.class, requireTaskName(taskName));
		return AsyncTaskResult.from(task);
	}

	@McpTool(
			name = "ta_control_task",
			title = "Stop or kill a TubeArchivist task",
			description = "Send stop or kill to a running TubeArchivist task by task ID. Requires an admin "
					+ "TubeArchivist API token.",
			annotations = @McpTool.McpAnnotations(
					title = "Stop or kill a TubeArchivist task",
					readOnlyHint = false,
					destructiveHint = false,
					idempotentHint = false,
					openWorldHint = false))
	public TaskControlResult controlTask(
			@McpToolParam(description = "Task ID to control", required = true) String taskId,
			@McpToolParam(description = "Command: stop or kill", required = true) String command) {
		String id = requireTaskId(taskId);
		if (command == null) {
			throw new IllegalArgumentException("command must be one of " + TASK_COMMANDS);
		}
		String normalized = command.strip().toLowerCase(Locale.ROOT);
		if (!TASK_COMMANDS.contains(normalized)) {
			throw new IllegalArgumentException("command must be one of " + TASK_COMMANDS);
		}
		this.client.postNoContent("/api/task/by-id/{taskId}/", Map.of(), new ApiTaskControlRequest(normalized), id);
		return new TaskControlResult(id, normalized, true);
	}

	@McpTool(
			name = "ta_upsert_schedule",
			title = "Create or update a TubeArchivist schedule",
			description = "Create or update the periodic schedule for a task: cron schedule string plus optional "
					+ "task-specific config object (for example {\"days\": 90}). Requires an admin TubeArchivist API "
					+ "token.",
			annotations = @McpTool.McpAnnotations(
					title = "Create or update a TubeArchivist schedule",
					readOnlyHint = false,
					destructiveHint = false,
					idempotentHint = true,
					openWorldHint = false))
	public Schedule upsertSchedule(
			@McpToolParam(description = "Task name, e.g. 'download_pending'", required = true) String taskName,
			@McpToolParam(description = "Cron expression, e.g. '0 0 * * *'", required = true) String schedule,
			@McpToolParam(description = "Optional task config object, e.g. {\"days\": 90}", required = false)
					Map<String, Object> config) {
		String name = requireTaskName(taskName);
		if (schedule == null || schedule.isBlank()) {
			throw new IllegalArgumentException("schedule must not be blank");
		}
		ApiSchedule saved = this.client.post("/api/task/schedule/{taskName}/", Map.of(),
				new ApiScheduleRequest(schedule.strip(), config), ApiSchedule.class, name);
		return Schedule.from(saved);
	}

	@McpTool(
			name = "ta_delete_schedule",
			title = "Delete a TubeArchivist schedule",
			description = "Delete the periodic schedule for a task. This does not delete archived videos. Requires "
					+ "an admin TubeArchivist API token.",
			annotations = @McpTool.McpAnnotations(
					title = "Delete a TubeArchivist schedule",
					readOnlyHint = false,
					destructiveHint = true,
					idempotentHint = true,
					openWorldHint = false))
	public DeleteScheduleResult deleteSchedule(
			@McpToolParam(description = "Task name, e.g. 'download_pending'", required = true) String taskName) {
		String name = requireTaskName(taskName);
		this.client.delete("/api/task/schedule/{taskName}/", Map.of(), name);
		return new DeleteScheduleResult(name, true);
	}

	private static List<TaskResult> mapTasks(ApiTaskResult[] tasks) {
		return (tasks == null) ? List.of()
				: Arrays.stream(tasks).map(TaskResult::from).toList();
	}

	private static String requireTaskName(String taskName) {
		if (taskName == null || !TASK_NAME.matcher(taskName.strip()).matches()) {
			throw new IllegalArgumentException("taskName must contain letters, digits, '_' or '-'");
		}
		return taskName.strip();
	}

	private static String requireTaskId(String taskId) {
		if (taskId == null || !TASK_NAME.matcher(taskId.strip()).matches()) {
			throw new IllegalArgumentException("taskId must contain letters, digits, '_' or '-'");
		}
		return taskId.strip();
	}

	private static List<String> cleanIds(String name, List<String> ids) {
		if (ids == null || ids.isEmpty()) {
			return null;
		}
		return ids.stream().map((id) -> {
			if (id == null || !TASK_NAME.matcher(id.strip()).matches()) {
				throw new IllegalArgumentException(name + " must contain valid IDs");
			}
			return id.strip();
		}).toList();
	}

}
