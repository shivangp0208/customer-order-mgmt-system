package com.shivangp0208.projects.customer_order_api_gateway.web.controller;

import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/debug")
public class TokenController {

    @GetMapping("/token")
    public Map<String, String> getToken(@RegisteredOAuth2AuthorizedClient OAuth2AuthorizedClient client) {
        Map<String, String> token = new HashMap<>();
        token.put("token", client.getAccessToken().getTokenValue());

        return token;
    }

}
