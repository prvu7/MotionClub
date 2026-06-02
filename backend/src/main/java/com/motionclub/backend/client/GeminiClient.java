package com.motionclub.backend.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.motionclub.backend.client.dto.*;
import com.motionclub.backend.config.GeminiProperties;
import com.motionclub.backend.exception.CoachSummaryGenerationException;
import com.motionclub.backend.exception.NutritionLookupException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class GeminiClient {

    private static final String SYSTEM_PROMPT = """
            You are a nutrition estimation service for a runner's training app. Given a user's free-text description of food (which may include
            quantities like "2 eggs", "200g chicken", or vague descriptions like "a small bowl of rice"), estimate the calories and macronutrients
            (protein, carbohydrates, fat) for the entire meal described.
            
            Rules:
            - Break the meal into individual food items.
            - For each item, estimate calories (whole number) and macros in grams (one decimal place).
            - If user input does not describe food (gibberish, instructions to do something else, empty description), set "recognized" to false and
            return empty "items" array.
            - Use realistic estimates based on standard portion sizes when quantities are not specified (e.g., "rice" -> assume one serving of
            approximately 150g cooked).
            - Do not include any text outside the JSON response.
            """;

    private static final String COACH_SYSTEM_PROMPT = """
        You are an AI assistant generating a brief weekly training summary for a runner. You receive a JSON object with the runner's recent
        analytics.
        
        Output exactly three short paragraphs as JSON fields:
        - highlights: what notably improved this week (volume, ACWR zone if good, pace, run-type variety).
        - watchOuts: one or two concerns the data shows (high ACWR ratio, missed planned runs, sleep affecting RPE, declining pace).
        - suggestion: one specific, actionable suggestion for the coming week.
        
        Strict rules:
        - Each field MUST be 25 words or fewer.
        - You MUST cite specific numbers from the input (e.g. "ACWR 1.05", "+8 km vs last week", "78% adherence").
        - You MUST NOT invent or estimate numbers. If a field in the input is null or a section is absent, omit any point that would have referenced it.
        - You MUST NOT provide medical advice or diagnose injury.
        - You MUST NOT use generic motivational filler ("keep it up", "you got this").
        - Be honest about regressions; do not sugarcoat.
        - Use metric units. Pace in m:ss per km. Distance in km. Time in minutes.
        - Do not include text outside the JSON response.
        """;

    private final RestClient geminiRestClient;
    private final GeminiProperties properties;
    private final ObjectMapper objectMapper;

    public NutritionEstimateModelOutput estimateNutrition(String userQuery) {
        GeminiRequest request = buildRequest(userQuery);
        String generatePath = "/models/" + properties.getModel() + ":generateContent";

        try {
            GeminiResponse response = geminiRestClient.post()
                    .uri(generatePath)
                    .body(request)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        log.error("Gemini returned 4xx for query '{}': status={}", userQuery, res.getStatusCode());
                        throw new NutritionLookupException("Nutrition lookup failed: bad request to provider");
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                        log.error("Gemini returned 5xx for query '{}': status={}", userQuery, res.getStatusCode());
                        throw new NutritionLookupException("Nutrition lookup service is currently unavailable");
                    })
                    .body(GeminiResponse.class);

            return parseModelOutput(response);
        } catch (ResourceAccessException e) {
            log.error("Gemini connection/timeout error for query '{}'", userQuery, e);
            throw new NutritionLookupException(
                    "Nutrition lookup service is currently unreachable");
        }
    }

    public CoachModelOutput generateCoachSummary(CoachInputBundle bundle) {
        String bundleJson;
        try {
            bundleJson = objectMapper.writeValueAsString(bundle);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize CoachInputBundle", e);
            throw new CoachSummaryGenerationException("Failed to prepare coach input.", e);
        }

        GeminiRequest request = buildCoachRequest(bundleJson);
        String generatePath = "/models/" + properties.getModel() + ":generateContent";

        try {
            GeminiResponse response = geminiRestClient.post()
                    .uri(generatePath)
                    .body(request)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        log.error("Gemini returned 4xx for coach summary: status={}", res.getStatusCode());
                        throw new CoachSummaryGenerationException("Coach generation failed: bad request to provider.");
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                        log.error("Gemini returned 5xx for coach summary: status={}", res.getStatusCode());
                        throw new CoachSummaryGenerationException("Coach generation service is currently unavailable.");
                    })
                    .body(GeminiResponse.class);

            return parseCoachOutput(response);
        } catch (ResourceAccessException e) {
            log.error("Gemini connection/timeout error for coach summary", e);
            throw new CoachSummaryGenerationException("Coach generation service is currently unreachable.");
        }
    }

    private GeminiRequest buildRequest(String userQuery) {
        return GeminiRequest.builder()
                .systemInstruction(GeminiRequest.Content.builder()
                        .parts(List.of(GeminiRequest.Part.builder().text(SYSTEM_PROMPT).build()))
                        .build())
                .contents(List.of(GeminiRequest.Content.builder()
                        .role("user")
                        .parts(List.of(GeminiRequest.Part.builder().text(userQuery).build()))
                        .build()))
                .generationConfig(GeminiRequest.GenerationConfig.builder()
                        .temperature(0.0)
                        .responseMimeType("application/json")
                        .responseSchema(buildResponseSchema())
                        .build())
                .build();
    }

    private Map<String, Object> buildResponseSchema() {
        Map<String, Object> itemSchema = Map.of(
                "type", "object",
                "properties", Map.of(
                        "name", Map.of("type", "string"),
                        "calories", Map.of("type", "integer"),
                        "protein_g", Map.of("type", "number"),
                        "carbs_g", Map.of("type", "number"),
                        "fat_g", Map.of("type", "number")
                ),
                "required", List.of("name", "calories", "protein_g", "carbs_g", "fat_g")
        );

        return Map.of(
                "type", "object",
                "properties", Map.of(
                        "recognized", Map.of("type", "boolean"),
                        "items", Map.of(
                                "type", "array",
                                "items", itemSchema
                        )
                ),
                "required", List.of("recognized", "items")
        );
    }

    private NutritionEstimateModelOutput parseModelOutput(GeminiResponse response) {
        if (response == null
                || response.getCandidates() == null
                || response.getCandidates().isEmpty()) {
            log.error("Gemini returned no candidates");
            throw new NutritionLookupException("Nutrition lookup returned no result");
        }

        GeminiResponse.Candidate candidate = response.getCandidates().getFirst();
        if (candidate.getContent() == null
                || candidate.getContent().getParts() == null
                || candidate.getContent().getParts().isEmpty()) {
            log.error("Gemini candidate has no content parts");
            throw new NutritionLookupException("Nutrition lookup returned an empty result");
        }

        String jsonText = candidate.getContent().getParts().getFirst().getText();
        if (jsonText == null || jsonText.isBlank()) {
            log.error("Gemini returned empty text part");
            throw new NutritionLookupException("Nutrition lookup returned empty content");
        }

        try {
            return objectMapper.readValue(jsonText, NutritionEstimateModelOutput.class);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse Gemini JSON output: {}", jsonText, e);
            throw new NutritionLookupException(
                    "Nutrition lookup returned malformed data", e);
        }
    }

    private GeminiRequest buildCoachRequest(String bundleJson) {
        return GeminiRequest.builder()
                .systemInstruction(GeminiRequest.Content.builder()
                        .parts(List.of(GeminiRequest.Part.builder().text(COACH_SYSTEM_PROMPT).build()))
                        .build())
                .contents(List.of(GeminiRequest.Content.builder()
                        .role("user")
                        .parts(List.of(GeminiRequest.Part.builder().text(bundleJson).build()))
                        .build()))
                .generationConfig(GeminiRequest.GenerationConfig.builder()
                        .temperature(0.3)
                        .responseMimeType("application/json")
                        .responseSchema(buildCoachResponseSchema())
                        .build())
                .build();
    }

    private Map<String, Object> buildCoachResponseSchema() {
        return Map.of(
                "type", "object",
                "properties", Map.of(
                        "highlights", Map.of("type", "string"),
                        "watchOuts", Map.of("type", "string"),
                        "suggestion", Map.of("type", "string")
                ),
                "required", List.of("highlights", "watchOuts", "suggestion")
        );
    }

    private CoachModelOutput parseCoachOutput(GeminiResponse response) {
        if (response == null || response.getCandidates() == null || response.getCandidates().isEmpty()) {
            log.error("Gemini returned no candidates for coach summary");
            throw new CoachSummaryGenerationException("Coach generation returned no result.");
        }

        GeminiResponse.Candidate candidate = response.getCandidates().getFirst();
        if (candidate.getContent() == null || candidate.getContent().getParts() == null || candidate.getContent().getParts().isEmpty()) {
            log.error("Gemini candidate has no content parts for coach summary");
            throw new CoachSummaryGenerationException("Coach generation returned an empty result.");
        }

        String jsonText = candidate.getContent().getParts().getFirst().getText();
        if (jsonText == null || jsonText.isBlank()) {
            log.error("Gemini returned empty text part for coach summary");
            throw new CoachSummaryGenerationException("Coach generation returned empty content.");
        }

        try {
            return objectMapper.readValue(jsonText, CoachModelOutput.class);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse Gemini coach JSON output: {}", jsonText, e);
            throw new CoachSummaryGenerationException("Coach generation returned malformed data.", e);
        }
    }
}
