package stream.happyhobo.tubearchivistmcp.model;

import stream.happyhobo.tubearchivistmcp.api.ApiPing;

/**
 * Connectivity and authentication diagnostics.
 */
public record SystemStatusResponse(String url, Probe health, PingStatus ping) {

	public record Probe(boolean ok, String error) {
	}

	public record PingStatus(boolean ok, String version, Integer user, String error) {

		public static PingStatus from(ApiPing ping) {
			return new PingStatus(true, ping.version(), ping.user(), null);
		}

	}

}
