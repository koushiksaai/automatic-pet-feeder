package com.petfeeder.furryfriend.controller;

import com.petfeeder.furryfriend.service.GeminiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/gemini")
public class GeminiController {

    @Autowired
    private GeminiService geminiService;

    @PostMapping("/describe")
    public Mono<ResponseEntity<?>> describeImage(@RequestBody Map<String, String> payload) {
        String base64ImageData = payload.get("image");
        if (base64ImageData == null || base64ImageData.isEmpty()) {
            return Mono.just(ResponseEntity.badRequest().body("Image data is required."));
        }

        return geminiService.getDescriptionFromImage(base64ImageData)
                .map(description -> ResponseEntity.ok(Map.of("description", description)));
    }
}

