package com.devotee.linkdin.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LinkedInService {

    private final WebClient webClient;

    @Value("${linkedin.client.id}")
    private String clientId;

    @Value("${linkedin.client.secret}")
    private String clientSecret;

    @Value("${linkedin.redirect.uri}")
    private String redirectUri;

    public String getAuthorizationUrl() {

        return "https://www.linkedin.com/oauth/v2/authorization" +
                "?response_type=code" +
                "&client_id=" + clientId +
                "&redirect_uri=" + redirectUri +
                "&scope=openid%20profile%20email%20w_member_social";
    }

    public String getAccessToken(String code) {

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();

        body.add("grant_type", "authorization_code");
        body.add("code", code);
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("redirect_uri", redirectUri);

        Map response = webClient.post()
                .uri("https://www.linkedin.com/oauth/v2/accessToken")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData(body))
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        return response.get("access_token").toString();
    }

    public String getPersonId(String accessToken) {

        Map response = webClient.get()
                .uri("https://api.linkedin.com/v2/userinfo")
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        return response.get("sub").toString();
    }

    public String createPost(String accessToken, String personId, String text) {

        Map<String, Object> payload = new HashMap<>();

        payload.put("author", "urn:li:person:" + personId);
        payload.put("lifecycleState", "PUBLISHED");

        Map<String, Object> visibility = new HashMap<>();
        visibility.put(
                "com.linkedin.ugc.MemberNetworkVisibility",
                "PUBLIC"
        );

        payload.put("visibility", visibility);

        Map<String, Object> commentary = new HashMap<>();
        commentary.put("text", text);

        Map<String, Object> shareContent = new HashMap<>();
        shareContent.put("shareCommentary", commentary);
        shareContent.put("shareMediaCategory", "NONE");

        Map<String, Object> specificContent = new HashMap<>();
        specificContent.put(
                "com.linkedin.ugc.ShareContent",
                shareContent
        );

        payload.put("specificContent", specificContent);

        return webClient.post()
                .uri("https://api.linkedin.com/v2/ugcPosts")
                .header("Authorization", "Bearer " + accessToken)
                .header("X-Restli-Protocol-Version", "2.0.0")
                .header("LinkedIn-Version", "202401")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
}