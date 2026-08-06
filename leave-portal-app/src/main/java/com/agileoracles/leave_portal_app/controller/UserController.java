package com.agileoracles.leave_portal_app.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class UserController {

    @GetMapping("/user")
    public Map<String, Object> getAuthenticatedUser(
            @AuthenticationPrincipal OidcUser user
    ) {
        Map<String, Object> response = new LinkedHashMap<>();

        response.put("name", user.getFullName());
        response.put("email", user.getEmail());
        response.put("picture", user.getPicture());

        return response;
    }
}