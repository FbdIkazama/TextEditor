package texteditor;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Version;
import java.time.Duration;
import java.util.Map;
import java.util.function.Consumer;

/* The client is forced to HTTP_1_1 to run Uvicorn server smootly avoiding any version mismatch */

public class HTTPClient {

    private final HttpClient client;
    private final ObjectMapper mapper;
    private static final String ASK_URL = "http://127.0.0.1:8000/gemini/ask";
    private static final String EMB_URL = "http://127.0.0.1:8000/gemini/load_embeddings";
    private static final String ASK_RAG_URL = "http://127.0.0.1:8000/gemini/ask_docs";
    private static final String DEL_EMB_URL = "http://127.0.0.1:8000/gemini/delete_document";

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
                    .uri(URI.create(ASK_URL))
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

    public void uploadDocument(String filename, String content, Consumer<String> onSuccess, Consumer<Throwable> onError) {
        try {
            Map<String, String> payload = Map.of(
                "filename", filename,
                "content", content
            );
            
            String jsonBody = mapper.writeValueAsString(payload);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(EMB_URL))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenApply(response -> {
                        if (response.statusCode() != 200) {
                            throw new RuntimeException("Server HTTP Error: " + response.statusCode());
                        }
                        return response.body();
                    })
                    .thenAccept(body -> {
                        javax.swing.SwingUtilities.invokeLater(() -> onSuccess.accept(body));
                    })
                    .exceptionally(ex -> {
                        javax.swing.SwingUtilities.invokeLater(() -> onError.accept(ex));
                        return null;
                    });
                    
        } catch (Exception e) {
            onError.accept(e);
        }
    }

    public void deleteEmbeddings(String filename, Consumer<String> onSuccess, Consumer<Throwable> onError) {
        try {

            Map<String, String> payload = Map.of("filename", filename);
            String jsonBody = mapper.writeValueAsString(payload);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(DEL_EMB_URL))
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
                            throw new RuntimeException("Error while parsing JSON response", e);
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

    public void askDocuments(String question, Consumer<String> onSuccess, Consumer<Throwable> onError) {
        try {
            Map<String, String> payload = Map.of("question", question);
            String jsonBody = mapper.writeValueAsString(payload);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ASK_RAG_URL))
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
                            throw new RuntimeException("Error while parsing JSON response", e);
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