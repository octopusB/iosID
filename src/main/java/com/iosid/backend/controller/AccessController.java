package com.iosid.backend.controller;

import com.iosid.backend.common.ApiResponse;
import com.iosid.backend.dto.AccessResponse;
import com.iosid.backend.security.AuthContext;
import com.iosid.backend.service.AccessService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/access")
public class AccessController {

    private final AccessService accessService;

    public AccessController(AccessService accessService) {
        this.accessService = accessService;
    }

    @GetMapping("/current")
    public ApiResponse<AccessResponse> current() {
        return ApiResponse.ok(accessService.currentAccess(AuthContext.getCurrentUserId()));
    }
}
