package stream.happyhobo.tubearchivistmcp.client;

import java.net.URI;
import java.net.http.HttpClient;
import java.util.Map;
import java.util.function.Supplier;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriBuilder;

import stream.happyhobo.tubearchivistmcp.api.ApiError;
import stream.happyhobo.tubearchivistmcp.config.TubeArchivistProperties;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

/**
 * Thin HTTP client for the TubeArchivist API.
 *
 * <p>Tool classes use this instead of talking to {@link RestClient} directly, so auth,
 * timeouts, JSON deserialization and error messages stay in one place. Responses are
 * deserialized into the typed DTOs in the {@code api} package, which mirror the
 * TubeArchivist OpenAPI schema.
 */
@Component
public class TubeArchivistClient {

	private static final int MAX_ERROR_BODY_CHARS = 500;

	private final RestClient restClient;

	private final ObjectMapper objectMapper;

	private final String baseUrl;

	public TubeArchivistClient(TubeArchivistProperties properties, ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
		this.baseUrl = properties.url();

		HttpClient httpClient = HttpClient.newBuilder()
			.connectTimeout(properties.connectTimeout())
			.build();
		JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
		requestFactory.setReadTimeout(properties.readTimeout());

		this.restClient = RestClient.builder()
			.baseUrl(this.baseUrl)
			.defaultHeader(HttpHeaders.AUTHORIZATION, "Token " + properties.token())
			.defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
			.requestFactory(requestFactory)
			.build();
	}

	public <T> T get(String path, Map<String, ?> query, Class<T> responseType, Object... uriVariables) {
		return exchange(HttpMethod.GET, path, query, null, responseType, uriVariables);
	}

	public <T> T post(String path, Map<String, ?> query, Object body, Class<T> responseType,
			Object... uriVariables) {
		return exchange(HttpMethod.POST, path, query, body, responseType, uriVariables);
	}

	public <T> T patch(String path, Map<String, ?> query, Object body, Class<T> responseType,
			Object... uriVariables) {
		return exchange(HttpMethod.PATCH, path, query, body, responseType, uriVariables);
	}

	public <T> T put(String path, Map<String, ?> query, Object body, Class<T> responseType,
			Object... uriVariables) {
		return exchange(HttpMethod.PUT, path, query, body, responseType, uriVariables);
	}

	public void delete(String path, Map<String, ?> query, Object... uriVariables) {
		execute(() -> {
			this.restClient.method(HttpMethod.DELETE)
				.uri(uriBuilder -> buildUri(uriBuilder, path, query, uriVariables))
				.retrieve()
				.toBodilessEntity();
			return null;
		});
	}

	public void postNoContent(String path, Map<String, ?> query, Object body, Object... uriVariables) {
		execute(() -> {
			RestClient.RequestBodySpec request = this.restClient.method(HttpMethod.POST)
				.uri(uriBuilder -> buildUri(uriBuilder, path, query, uriVariables));
			if (body != null) {
				request.contentType(MediaType.APPLICATION_JSON).body(body);
			}
			request.retrieve().toBodilessEntity();
			return null;
		});
	}

	private <T> T exchange(HttpMethod method, String path, Map<String, ?> query, Object body,
			Class<T> responseType, Object... uriVariables) {
		return execute(() -> {
			RestClient.RequestBodySpec request = this.restClient.method(method)
				.uri(uriBuilder -> buildUri(uriBuilder, path, query, uriVariables));
			if (body != null) {
				request.contentType(MediaType.APPLICATION_JSON).body(body);
			}
			return request.retrieve().body(responseType);
		});
	}

	private <T> T execute(Supplier<T> request) {
		try {
			return request.get();
		}
		catch (RestClientResponseException ex) {
			int status = ex.getStatusCode().value();
			throw new TubeArchivistException(status,
					"TubeArchivist returned HTTP " + status + ": " + summarize(ex.getResponseBodyAsString()), ex);
		}
		catch (ResourceAccessException ex) {
			throw new TubeArchivistException(0,
					"Cannot reach TubeArchivist at " + this.baseUrl + ": " + ex.getMessage(), ex);
		}
		catch (RestClientException ex) {
			throw new TubeArchivistException(0,
					"Invalid response from TubeArchivist: " + ex.getMessage(), ex);
		}
	}

	private URI buildUri(UriBuilder uriBuilder, String path, Map<String, ?> query, Object... uriVariables) {
		uriBuilder.path(path);
		if (query != null) {
			query.forEach((name, value) -> {
				if (value != null) {
					uriBuilder.queryParam(name, value.toString());
				}
			});
		}
		return uriBuilder.build(uriVariables);
	}

	private String summarize(String body) {
		if (body == null || body.isBlank()) {
			return "(empty response body)";
		}
		try {
			ApiError error = this.objectMapper.readValue(body, ApiError.class);
			String message = error.bestMessage();
			if (message != null) {
				return truncate(message.strip());
			}
		}
		catch (JacksonException ignored) {
			// Not a modeled error body: fall back to the raw text below.
		}
		return truncate(body.strip());
	}

	private String truncate(String text) {
		return (text.length() <= MAX_ERROR_BODY_CHARS) ? text
				: text.substring(0, MAX_ERROR_BODY_CHARS) + "...";
	}

}
