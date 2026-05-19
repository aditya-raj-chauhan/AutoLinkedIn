package com.devotee.linkdin.controller;

import com.devotee.linkdin.service.GroqService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/groq")
@RequiredArgsConstructor
public class GroqController {

    private final GroqService groqService;

    @GetMapping("/generate")
    public String generateContent() {

        return groqService.generateLinkedInContent();
    }
}