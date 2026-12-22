package stream.happyhobo.tubearchivistmcp.model;

/**
 * Result of sending a stop/kill command to a task.
 */
public record TaskControlResult(String taskId, String command, boolean submitted) {

}
