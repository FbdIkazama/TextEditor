package texteditor;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Version;
import java.time.Duration;
import java.util.function.Consumer;

/* The client is forced down to version HTTP_1_1 to run Uvicorn server smootly avoiding any version mismatch */

public class HTTPClient {

    private final HttpClient client;
    private final ObjectMapper mapper;
    private static final String SERVER_URL = "http://127.0.0.1:8000/gemini/ask";

    public HTTPClient() {
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .version(Version.HTTP_1_1)
                .build();
        this.mapper = new ObjectMapper();
    }

    /**
     * Send the prompt asynchronously to the python server.
     * @param textPrompt The text to be sent.
     * @param onSuccess  Function to be executed on response receive.
     * @param onError    Function to be executed if any errors occurs.
     */
    public void sendPrompt(String textPrompt, Consumer<String> onSuccess, Consumer<Throwable> onError) {
        try {
            AIRequest requestBody = new AIRequest(textPrompt);
            String jsonBody = mapper.writeValueAsString(requestBody);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SERVER_URL))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenApply(response -> {
                        if (response.statusCode() != 200) {
                            throw new RuntimeException("Server Error: " + response.statusCode());
                        }
                        return response.body();
                    })
                    .thenAccept(jsonResponse -> {
                        try {
                            AIResponse responseObj = mapper.readValue(jsonResponse, AIResponse.class);
                            onSuccess.accept(responseObj.getReply());
                        } catch (Exception e) {
                            throw new RuntimeException("Error while parsing JSON responde", e);
                        }
                    })
                    .exceptionally(ex -> {
                        onError.accept(ex);
                        return null;
                    });

        } catch (Exception e) {
            onError.accept(e);
        }
    }
}