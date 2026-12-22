package stream.happyhobo.tubearchivistmcp.client;

/**
 * Raised when a TubeArchivist request fails. The message is safe to show to an MCP client:
 * it never contains the configured API token.
 */
public class TubeArchivistException extends RuntimeException {

	private final int statusCode;

	public TubeArchivistException(int statusCode, String message, Throwable cause) {
		super(message, cause);
		this.statusCode = statusCode;
	}

	/**
	 * HTTP status returned by TubeArchivist, or {@code 0} when the instance was unreachable.
	 */
	public int getStatusCode() {
		return statusCode;
	}

}
