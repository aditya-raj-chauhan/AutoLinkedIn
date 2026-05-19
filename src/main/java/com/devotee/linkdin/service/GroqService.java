package com.devotee.linkdin.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class GroqService {

    private final WebClient webClient;

    @Value("${groq.api.key}")
    private String groqApiKey;

    public String generateLinkedInContent() {

        String prompt = "Check latest trends in AI, software development, automation, startups, backend engineering, Spring Boot, React, cloud computing, APIs, and developer tools. Then generate a professional and engaging LinkedIn post. " +
                "Start EXACTLY with: 🚀 This content is generated with Groq AI API and shared with LinkedIn Dev API by an automation system developed by Aditya Raj Chauhan. " +
                "Use emojis, formatting, hooks, bullet points, trending hashtags, strong readability, modern style, and professional tone.";

        Map<String, Object> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put(
                "content",
                "You are an expert LinkedIn content strategist."
        );

        Map<String, Object> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", prompt);

        Map<String, Object> body = new HashMap<>();
        body.put("model", "llama-3.3-70b-versatile");
        body.put(
                "messages",
                List.of(systemMessage, userMessage)
        );
        body.put("temperature", 0.9);
        body.put("max_tokens", 1200);

        Map response = webClient.post()
                .uri("https://api.groq.com/openai/v1/chat/completions")
                .header("Authorization", "Bearer " + groqApiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        List choices = (List) response.get("choices");

        Map firstChoice = (Map) choices.get(0);

        Map message = (Map) firstChoice.get("message");

        return message.get("content").toString();
    }
}