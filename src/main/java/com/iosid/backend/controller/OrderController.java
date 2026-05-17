package com.iosid.backend.controller;

import com.iosid.backend.common.ApiResponse;
import com.iosid.backend.dto.CreateOrderRequest;
import com.iosid.backend.dto.OrderResponse;
import com.iosid.backend.security.AuthContext;
import com.iosid.backend.service.OrderService;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ApiResponse<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        return ApiResponse.ok(orderService.create(AuthContext.getCurrentUserId(), request));
    }

    @GetMapping("/{orderNo}")
    public ApiResponse<OrderResponse> get(@PathVariable String orderNo) {
        return ApiResponse.ok(orderService.get(AuthContext.getCurrentUserId(), orderNo));
    }

    @PostMapping("/{orderNo}/alipay-query")
    public ApiResponse<OrderResponse> queryAlipay(@PathVariable String orderNo) {
        return ApiResponse.ok(orderService.queryAlipayAndSync(AuthContext.getCurrentUserId(), orderNo));
    }
}
