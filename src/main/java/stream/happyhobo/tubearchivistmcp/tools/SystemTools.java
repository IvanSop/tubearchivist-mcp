package stream.happyhobo.tubearchivistmcp.tools;

import java.util.Map;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

import stream.happyhobo.tubearchivistmcp.api.ApiPing;
import stream.happyhobo.tubearchivistmcp.client.TubeArchivistClient;
import stream.happyhobo.tubearchivistmcp.client.TubeArchivistException;
import stream.happyhobo.tubearchivistmcp.config.TubeArchivistProperties;
import stream.happyhobo.tubearchivistmcp.model.SystemStatusResponse;

/**
 * Connectivity and authentication diagnostics.
 */
@Component
public class SystemTools {

	private final TubeArchivistClient client;

	private final String baseUrl;

	public SystemTools(TubeArchivistClient client, TubeArchivistProperties properties) {
		this.client = client;
		this.baseUrl = properties.url();
	}

	@McpTool(
			name = "ta_system_status",
			title = "TubeArchivist system status",
			description = "Check connectivity and API-token authentication against the configured TubeArchivist instance. "
					+ "Calls /api/health/ (no auth) and /api/ping/ (token auth). Use this first when other tools fail.",
			annotations = @McpTool.McpAnnotations(
					title = "TubeArchivist system status",
					readOnlyHint = true,
					destructiveHint = false,
					idempotentHint = true,
					openWorldHint = false))
	public SystemStatusResponse systemStatus() {
		return new SystemStatusResponse(this.baseUrl, probe("/api/health/"), probePing("/api/ping/"));
	}

	private SystemStatusResponse.Probe probe(String path) {
		try {
			this.client.get(path, Map.of(), String.class);
			return new SystemStatusResponse.Probe(true, null);
		}
		catch (TubeArchivistException ex) {
			return new SystemStatusResponse.Probe(false, ex.getMessage());
		}
	}

	private SystemStatusResponse.PingStatus probePing(String path) {
		try {
			ApiPing response = this.client.get(path, Map.of(), ApiPing.class);
			return SystemStatusResponse.PingStatus.from(response);
		}
		catch (TubeArchivistException ex) {
			return new SystemStatusResponse.PingStatus(false, null, null, ex.getMessage());
		}
	}

}
