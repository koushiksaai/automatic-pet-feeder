package com.petfeeder.furryfriend.service;

import com.petfeeder.furryfriend.dto.GeminiRequest;
import com.petfeeder.furryfriend.dto.GeminiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

@Service
public class GeminiService {

    private final WebClient webClient;

    @Value("${gemini.api.key}")
    private String apiKey;

    public GeminiService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://generativelanguage.googleapis.com").build();
    }

    public Mono<String> getDescriptionFromImage(String base64ImageData) {
        String url = "/v1beta/models/gemini-2.5-flash-preview-05-20:generateContent?key=" + apiKey;

        String prompt = "You are an activity monitor looking at a live webcam feed. " +
                "In one short sentence, describe the main person or pet and their primary action. " +
                "For example: 'A person is looking at the camera', 'A dog is walking by', or 'The room appears to be empty'. " +
                "If the image is too blurry or nothing is happening, just say 'Activity unclear'.";

        // Correctly build the request using the updated DTO structure
        GeminiRequest.InlineData inlineData = new GeminiRequest.InlineData("image/jpeg", base64ImageData);

        List<GeminiRequest.Part> parts = new ArrayList<>();
        parts.add(new GeminiRequest.Part(prompt));
        parts.add(new GeminiRequest.Part(inlineData));

        GeminiRequest.Content content = new GeminiRequest.Content();
        content.setParts(parts);

        GeminiRequest request = new GeminiRequest();
        request.setContents(List.of(content));

        return this.webClient.post()
                .uri(url)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(GeminiResponse.class)
                .map(response -> {
                    if (response != null && response.getCandidates() != null && !response.getCandidates().isEmpty()) {
                        GeminiResponse.Candidate candidate = response.getCandidates().get(0);
                        if (candidate.getContent() != null && candidate.getContent().getParts() != null && !candidate.getContent().getParts().isEmpty()) {
                            return candidate.getContent().getParts().get(0).getText();
                        }
                    }
                    return "Unable to get description from API response.";
                })
                .onErrorResume(e -> {
                    System.err.println("Error calling Gemini API: " + e.getMessage());
                    return Mono.just("Analysis failed due to a server error.");
                });
    }
}