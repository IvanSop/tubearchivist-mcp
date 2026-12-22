package stream.happyhobo.tubearchivistmcp.security;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import stream.happyhobo.tubearchivistmcp.config.McpAuthProperties;

import static org.assertj.core.api.Assertions.assertThat;

class McpAuthFilterTests {

	private final McpAuthFilter filter = new McpAuthFilter(new McpAuthProperties("mcp-secret"));

	@Test
	void rejectsMissingAuthorization() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/mcp");
		MockHttpServletResponse response = new MockHttpServletResponse();
		MockFilterChain chain = new MockFilterChain();

		this.filter.doFilter(request, response, chain);

		assertThat(response.getStatus()).isEqualTo(401);
		assertThat(response.getHeader(HttpHeaders.WWW_AUTHENTICATE)).isEqualTo("Bearer");
		assertThat(response.getContentAsString()).isEqualTo("{\"error\":\"unauthorized\"}");
		assertThat(chain.getRequest()).isNull();
	}

	@Test
	void rejectsWrongToken() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/mcp");
		request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer wrong");
		MockHttpServletResponse response = new MockHttpServletResponse();
		MockFilterChain chain = new MockFilterChain();

		this.filter.doFilter(request, response, chain);

		assertThat(response.getStatus()).isEqualTo(401);
		assertThat(chain.getRequest()).isNull();
	}

	@Test
	void acceptsCorrectBearerToken() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/mcp");
		request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer mcp-secret");
		MockHttpServletResponse response = new MockHttpServletResponse();
		MockFilterChain chain = new MockFilterChain();

		this.filter.doFilter(request, response, chain);

		assertThat(chain.getRequest()).isSameAs(request);
	}

	@Test
	void acceptsSchemeCaseInsensitively() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/mcp");
		request.addHeader(HttpHeaders.AUTHORIZATION, "bearer mcp-secret");
		MockHttpServletResponse response = new MockHttpServletResponse();
		MockFilterChain chain = new MockFilterChain();

		this.filter.doFilter(request, response, chain);

		assertThat(chain.getRequest()).isSameAs(request);
	}

}
