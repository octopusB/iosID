package com.iosid.backend.controller;

import com.iosid.backend.common.ApiResponse;
import com.iosid.backend.dto.MeResponse;
import com.iosid.backend.security.AuthContext;
import com.iosid.backend.service.AuthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class UserController {

    private final AuthService authService;

    public UserController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/me")
    public ApiResponse<MeResponse> me() {
        return ApiResponse.ok(authService.me(AuthContext.getCurrentUserId()));
    }
}
