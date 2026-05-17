package com.iosid.backend.controller;

import com.iosid.backend.common.ApiResponse;
import com.iosid.backend.dto.OrderResponse;
import com.iosid.backend.dto.PaymentWebhookRequest;
import com.iosid.backend.service.AlipayPaymentService;
import com.iosid.backend.service.OrderService;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final OrderService orderService;
    private final AlipayPaymentService alipayPaymentService;

    public PaymentController(OrderService orderService, AlipayPaymentService alipayPaymentService) {
        this.orderService = orderService;
        this.alipayPaymentService = alipayPaymentService;
    }

    @PostMapping("/webhook")
    public ApiResponse<OrderResponse> webhook(@Valid @RequestBody PaymentWebhookRequest request) {
        return ApiResponse.ok(orderService.markPaidByWebhook(request));
    }

    @PostMapping(value = "/alipay/notify", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public String alipayNotify(HttpServletRequest request) {
        if (!alipayPaymentService.verifyNotify(request)) {
            return "failure";
        }
        Map<String, String> params = alipayPaymentService.extractParams(request);
        String tradeStatus = params.get("trade_status");
        if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
            orderService.markPaidFromAlipay(params.get("out_trade_no"), params.get("trade_no"));
        }
        return "success";
    }
}
