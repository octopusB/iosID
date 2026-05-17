package com.iosid.backend.controller;

import com.iosid.backend.common.ApiResponse;
import com.iosid.backend.dto.AlipayConfigRequest;
import com.iosid.backend.dto.AlipayConfigResponse;
import com.iosid.backend.service.AdminService;
import com.iosid.backend.service.AlipayConfigService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final AlipayConfigService alipayConfigService;

    public AdminController(AdminService adminService, AlipayConfigService alipayConfigService) {
        this.adminService = adminService;
        this.alipayConfigService = alipayConfigService;
    }

    @GetMapping("/alipay-config")
    public ApiResponse<AlipayConfigResponse> alipayConfig(@RequestHeader(value = "X-Admin-Password", required = false) String password) {
        adminService.requireAdmin(password);
        return ApiResponse.ok(alipayConfigService.currentResponse());
    }

    @PostMapping("/alipay-config")
    public ApiResponse<AlipayConfigResponse> saveAlipayConfig(
            @RequestHeader(value = "X-Admin-Password", required = false) String password,
            @RequestBody AlipayConfigRequest request
    ) {
        adminService.requireAdmin(password);
        return ApiResponse.ok("支付宝配置已保存", alipayConfigService.save(request));
    }
}
