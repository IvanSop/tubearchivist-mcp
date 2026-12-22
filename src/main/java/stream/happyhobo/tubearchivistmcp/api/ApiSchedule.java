package stream.happyhobo.tubearchivistmcp.api;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Periodic task schedule.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiSchedule(
		String name,
		String schedule,
		@JsonProperty("schedule_human") String scheduleHuman,
		@JsonProperty("last_run_at") String lastRunAt,
		Map<String, Object> config) {

}
