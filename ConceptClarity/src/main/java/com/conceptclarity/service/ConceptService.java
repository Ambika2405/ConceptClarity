package com.conceptclarity.service;

import com.conceptclarity.model.ConceptRequest;
import com.conceptclarity.model.ConceptResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class ConceptService {

    @Value("${groq.api.key}")
    private String apiKey;

    private static final String GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public ConceptResponse explain(ConceptRequest request) throws Exception {
        String prompt = buildPrompt(request);

        String body = mapper.writeValueAsString(
            mapper.createObjectNode()
                .put("model", "llama-3.3-70b-versatile")
                .put("max_tokens", 1024)
                .set("messages", mapper.createArrayNode().add(
                    mapper.createObjectNode()
                        .put("role", "user")
                        .put("content", prompt)
                ))
        );

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(GROQ_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        JsonNode json = mapper.readTree(response.body());

        if (json.has("error")) {
            String apiError = json.at("/error/message").asText("Unknown error");
            throw new RuntimeException("Groq API error: " + apiError);
        }

        String explanation = json.at("/choices/0/message/content").asText();

        if (explanation == null || explanation.isBlank()) {
            throw new RuntimeException("Empty response. Raw: " + response.body());
        }

        return new ConceptResponse(
                request.getConcept(),
                request.getLevel().name(),
                request.getType().name(),
                explanation
        );
    }

    private String buildPrompt(ConceptRequest request) {
        String levelDesc = switch (request.getLevel()) {
            case BEGINNER     -> "a complete beginner with no prior knowledge";
            case INTERMEDIATE -> "someone with basic understanding";
            case ADVANCED     -> "an experienced developer or expert";
        };

        String typeInstruction = switch (request.getType()) {
            case DEFINITION   -> "Give a clear and concise definition only.";
            case DETAILED     -> "Give a thorough and detailed explanation with examples.";
            case STEP_BY_STEP -> "Explain step-by-step in a numbered list format.";
        };

        return String.format("Explain the concept '%s' for %s. %s",
                request.getConcept(), levelDesc, typeInstruction);
    }
}
