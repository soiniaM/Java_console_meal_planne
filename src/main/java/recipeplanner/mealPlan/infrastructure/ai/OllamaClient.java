package recipeplanner.mealPlan.infrastructure;


package recipeplanner.mealPlan.infrastructure.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class OllamaClient {

    private static final String OLLAMA_URL =
            "http://localhost:11434/api/chat";

    private static final String MODEL = "llama3.2";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public OllamaClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        this.objectMapper = new ObjectMapper();
    }

    public String generateResponse(String prompt)
            throws IOException, InterruptedException {

        // Build the request body
        ObjectNode requestBody = objectMapper.createObjectNode();
        requestBody.put("model", MODEL);
        requestBody.put("stream", false);

        var messages = requestBody.putArray("messages");
        var message = messages.addObject();

        message.put("role", "user");
        message.put("content", prompt);

        // Convert the request body to JSON
        String jsonBody = objectMapper.writeValueAsString(requestBody);

        // Build the HTTP request
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(OLLAMA_URL))
                .timeout(Duration.ofMinutes(2))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        // Send the request
        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        // Check the HTTP status
        if (response.statusCode() < 200
                || response.statusCode() >= 300) {
            throw new IOException(
                    "Ollama request failed with HTTP status "
                            + response.statusCode()
            );
        }

        // Extract the assistant's response from the JSON
        JsonNode responseJson =
                objectMapper.readTree(response.body());

        JsonNode content =
                responseJson.path("message").path("content");

        if (!content.isTextual()) {
            throw new IOException(
                    "Ollama returned an invalid response format."
            );
        }

        return content.asText();
    }
}
