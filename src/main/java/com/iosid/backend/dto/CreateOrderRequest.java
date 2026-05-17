package com.iosid.backend.dto;

import javax.validation.constraints.NotBlank;

public class CreateOrderRequest {

    @NotBlank(message = "不能为空")
    private String paymentChannel;

    public String getPaymentChannel() {
        return paymentChannel;
    }

    public void setPaymentChannel(String paymentChannel) {
        this.paymentChannel = paymentChannel;
    }
}
