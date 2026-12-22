package stream.happyhobo.tubearchivistmcp.api;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Request body for POST /api/task/schedule/{task_name}/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiScheduleRequest(String schedule, Map<String, Object> config) {

}
