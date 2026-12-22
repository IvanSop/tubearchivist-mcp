package stream.happyhobo.tubearchivistmcp.model;

import java.util.Map;

import stream.happyhobo.tubearchivistmcp.api.ApiSchedule;

/**
 * Periodic task schedule.
 */
public record Schedule(
		String name,
		String schedule,
		String scheduleHuman,
		String lastRunAt,
		Map<String, Object> config) {

	public static Schedule from(ApiSchedule schedule) {
		return new Schedule(
				schedule.name(),
				schedule.schedule(),
				schedule.scheduleHuman(),
				schedule.lastRunAt(),
				(schedule.config() != null) ? schedule.config() : Map.of());
	}

}
