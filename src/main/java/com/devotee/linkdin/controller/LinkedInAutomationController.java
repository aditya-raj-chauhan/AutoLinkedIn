package com.devotee.linkdin.controller;

import com.devotee.linkdin.dto.LinkedInPostRequest;
import com.devotee.linkdin.service.LinkedInService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/automation")
@RequiredArgsConstructor
public class LinkedInAutomationController {

    private final LinkedInService linkedInService;

    private String accessToken;

    @GetMapping("/set-token")
    public ResponseEntity<String> setToken(
            @RequestParam String token
    ) {

        this.accessToken = token;

        return ResponseEntity.ok(
                "Access Token Stored Successfully"
        );
    }

    @PostMapping("/publish")
    public ResponseEntity<?> publishPost(
            @RequestBody LinkedInPostRequest request
    ) {

        try {

            if (accessToken == null || accessToken.isBlank()) {

                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("Access Token Missing");
            }

            if (request.getText() == null ||
                    request.getText().isBlank()) {

                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("Post Content Missing");
            }

            String personId =
                    linkedInService.getPersonId(accessToken);

            linkedInService.createPost(
                    accessToken,
                    personId,
                    request.getText()
            );

            return ResponseEntity.ok(
                    "Post Published Successfully"
            );

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }
}