package stream.happyhobo.tubearchivistmcp.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.core.Ordered;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import stream.happyhobo.tubearchivistmcp.config.McpAuthProperties;

/**
 * Requires {@code Authorization: Bearer <MCP_AUTH_TOKEN>} on every inbound HTTP
 * request, so the MCP endpoint is never exposed without authorization.
 */
@Component
@Profile("!stdio")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class McpAuthFilter extends OncePerRequestFilter {

	private static final String BEARER_PREFIX = "Bearer ";

	private static final byte[] UNAUTHORIZED_BODY = "{\"error\":\"unauthorized\"}"
		.getBytes(StandardCharsets.UTF_8);

	private final byte[] expectedToken;

	public McpAuthFilter(McpAuthProperties properties) {
		this.expectedToken = properties.token().getBytes(StandardCharsets.UTF_8);
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (isAuthorized(authorization)) {
			filterChain.doFilter(request, response);
			return;
		}
		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding(StandardCharsets.UTF_8.name());
		response.getOutputStream().write(UNAUTHORIZED_BODY);
	}

	private boolean isAuthorized(String authorization) {
		if (authorization == null || !authorization.regionMatches(true, 0, BEARER_PREFIX, 0,
				BEARER_PREFIX.length())) {
			return false;
		}
		String supplied = authorization.substring(BEARER_PREFIX.length()).strip();
		return !supplied.isEmpty()
				&& MessageDigest.isEqual(this.expectedToken, supplied.getBytes(StandardCharsets.UTF_8));
	}

}
