package application.api;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import application.model.Event;
import application.model.User;

/**
 * Talks to the Spring Boot API. Server URL comes from (first match):
 * -Dapi.url=..., the EASY_EVENTS_API environment variable, or http://localhost:8080.
 */
public final class ApiClient {

	private static final ApiClient INSTANCE = new ApiClient();

	private final String baseUrl;
	private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
	private final ObjectMapper json = new ObjectMapper()
			.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

	private ApiClient() {
		String url = System.getProperty("api.url");
		if (url == null || url.isBlank()) url = System.getenv("EASY_EVENTS_API");
		if (url == null || url.isBlank()) url = "http://localhost:8080";
		baseUrl = url.replaceAll("/+$", "");
	}

	public static ApiClient get() {
		return INSTANCE;
	}

	// ---- auth -------------------------------------------------------------

	public void login(String username, String password) throws ApiException {
		startSession(send("POST", "/api/auth/login", Map.of("username", username, "password", password), false));
	}

	public void register(String username, String password, String displayName, String email) throws ApiException {
		startSession(send("POST", "/api/auth/register",
				Map.of("username", username, "password", password, "displayName", displayName, "email", email), false));
	}

	private void startSession(String body) throws ApiException {
		try {
			JsonNode node = json.readTree(body);
			Session.start(node.get("token").asText(), json.treeToValue(node.get("user"), User.class));
		} catch (IOException e) {
			throw new ApiException(500, "Unexpected response from server");
		}
	}

	// ---- events -----------------------------------------------------------

	public List<Event> events() throws ApiException {
		return readList(send("GET", "/api/events", null, true));
	}

	public List<Event> events(LocalDate from, LocalDate to) throws ApiException {
		String q = "?from=" + enc(from.toString()) + "&to=" + enc(to.toString());
		return readList(send("GET", "/api/events" + q, null, true));
	}

	public void createEvent(Event e) throws ApiException {
		send("POST", "/api/events", e, true);
	}

	public void deleteEvent(long id) throws ApiException {
		send("DELETE", "/api/events/" + id, null, true);
	}

	// ---- plumbing ---------------------------------------------------------

	private List<Event> readList(String body) throws ApiException {
		try {
			return json.readValue(body, new TypeReference<List<Event>>() {});
		} catch (IOException e) {
			throw new ApiException(500, "Unexpected response from server");
		}
	}

	private String send(String method, String path, Object body, boolean auth) throws ApiException {
		try {
			HttpRequest.Builder req = HttpRequest.newBuilder(URI.create(baseUrl + path))
					.timeout(Duration.ofSeconds(15))
					.header("Accept", "application/json");
			if (auth && Session.token() != null) {
				req.header("Authorization", "Bearer " + Session.token());
			}
			if (body != null) {
				req.header("Content-Type", "application/json")
				   .method(method, HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)));
			} else {
				req.method(method, HttpRequest.BodyPublishers.noBody());
			}
			HttpResponse<String> res = http.send(req.build(), HttpResponse.BodyHandlers.ofString());
			if (res.statusCode() >= 400) {
				throw new ApiException(res.statusCode(), errorMessage(res));
			}
			return res.body();
		} catch (IOException e) {
			throw new ApiException(0, "Cannot reach the server at " + baseUrl);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new ApiException(0, "Request interrupted");
		}
	}

	private String errorMessage(HttpResponse<String> res) {
		try {
			JsonNode node = json.readTree(res.body());
			if (node != null && node.hasNonNull("message")) return node.get("message").asText();
		} catch (IOException ignored) {
			// fall through
		}
		return res.statusCode() == 401 ? "Your session has expired. Please log in again." : "Request failed (" + res.statusCode() + ")";
	}

	private static String enc(String s) {
		return URLEncoder.encode(s, StandardCharsets.UTF_8);
	}
}
