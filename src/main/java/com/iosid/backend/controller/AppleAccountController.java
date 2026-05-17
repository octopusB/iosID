package com.iosid.backend.controller;

import com.iosid.backend.common.ApiResponse;
import com.iosid.backend.dto.AppleAccountListResponse;
import com.iosid.backend.dto.CredentialResponse;
import com.iosid.backend.security.AuthContext;
import com.iosid.backend.service.AppleAccountService;
import javax.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/apple-accounts")
public class AppleAccountController {

    private final AppleAccountService appleAccountService;

    public AppleAccountController(AppleAccountService appleAccountService) {
        this.appleAccountService = appleAccountService;
    }

    @GetMapping
    public ApiResponse<AppleAccountListResponse> list() {
        return ApiResponse.ok(appleAccountService.list(AuthContext.getCurrentUserId()));
    }

    @GetMapping("/{id}/credential")
    public ApiResponse<CredentialResponse> credential(@PathVariable Long id, HttpServletRequest request) {
        return ApiResponse.ok(appleAccountService.credential(AuthContext.getCurrentUserId(), id, request));
    }
}
