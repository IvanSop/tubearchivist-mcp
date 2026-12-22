package stream.happyhobo.tubearchivistmcp.model;

/**
 * Result of deleting a periodic schedule.
 */
public record DeleteScheduleResult(String taskName, boolean deleted) {

}
