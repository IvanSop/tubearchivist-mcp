package stream.happyhobo.tubearchivistmcp.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Request body for POST /api/task/by-id/{task_id}/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiTaskControlRequest(String command) {

}
