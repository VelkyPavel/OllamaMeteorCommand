package com.pavel.meteorcommands.ollama;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

/**
 * Minimal client for the local <a href="https://ollama.com">Ollama</a> HTTP API.
 * All methods are blocking and must be called off the client thread.
 */
public class OllamaClient {
    private static final Gson GSON = new Gson();

    private final HttpClient client = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5))
        .build();

    /**
     * Sends a single non-streaming {@code /api/chat} request and returns the assistant's reply.
     *
     * @param baseUrl      Ollama base URL, e.g. {@code http://localhost:11434}
     * @param model        model tag to run the request against
     * @param systemPrompt system prompt, may be blank
     * @param history      previous chat lines used as context, may be empty
     * @param prompt        the current user prompt
     * @param timeout      full request timeout
     * @return the assistant reply, never {@code null} (may be empty)
     */
    public String chat(String baseUrl, String model, String systemPrompt, List<String> history, String prompt, Duration timeout)
        throws IOException, InterruptedException {
        JsonArray messages = new JsonArray();

        if (systemPrompt != null && !systemPrompt.isBlank()) messages.add(message("system", systemPrompt.strip()));
        if (history != null) {
            for (String line : history) {
                if (line != null && !line.isBlank()) messages.add(message("user", line.strip()));
            }
        }
        messages.add(message("user", prompt.strip()));

        JsonObject body = new JsonObject();
        body.addProperty("model", model);
        body.addProperty("stream", false);
        body.add("messages", messages);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(normalizeBaseUrl(baseUrl) + "/api/chat"))
            .header("Content-Type", "application/json")
            .timeout(timeout)
            .POST(HttpRequest.BodyPublishers.ofString(GSON.toJson(body)))
            .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Ollama returned HTTP " + response.statusCode() + firstLine(response.body()));
        }

        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
        if (json.has("error")) throw new IOException("Ollama error: " + json.get("error").getAsString());

        JsonObject message = json.has("message") && json.get("message").isJsonObject()
            ? json.getAsJsonObject("message")
            : null;
        if (message == null || !message.has("content")) throw new IOException("Malformed response from Ollama");

        return message.get("content").getAsString();
    }

    private static JsonObject message(String role, String content) {
        JsonObject message = new JsonObject();
        message.addProperty("role", role);
        message.addProperty("content", content);
        return message;
    }

    private static String normalizeBaseUrl(String baseUrl) {
        String url = baseUrl == null ? "" : baseUrl.trim();
        if (url.isEmpty()) url = "http://localhost:11434";
        while (url.endsWith("/")) url = url.substring(0, url.length() - 1);
        return url;
    }

    private static String firstLine(String body) {
        if (body == null || body.isBlank()) return "";
        String line = body.strip();
        int newline = line.indexOf('\n');
        return ": " + (newline < 0 ? line : line.substring(0, newline));
    }
}
