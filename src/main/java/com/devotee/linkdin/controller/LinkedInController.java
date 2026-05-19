package com.devotee.linkdin.controller;


import com.devotee.linkdin.dto.LinkedInPostRequest;
import com.devotee.linkdin.service.LinkedInService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/linkedin")
@RequiredArgsConstructor
public class LinkedInController {

    private final LinkedInService linkedInService;

    private String accessToken;

    @GetMapping("/login")
    public String login() {

        return linkedInService.getAuthorizationUrl();
    }

    @GetMapping("/callback")
    public String callback(@RequestParam String code) {

        accessToken = linkedInService.getAccessToken(code);

        return "Access Token Generated Successfully";
    }

    @PostMapping("/post")
    public String createPost(@RequestBody LinkedInPostRequest request) {

        String personId = linkedInService.getPersonId(accessToken);

        return linkedInService.createPost(
                accessToken,
                personId,
                request.getText()
        );
    }
}
