package com.iosid.backend.dto;

import javax.validation.constraints.NotBlank;

public class PaymentWebhookRequest {

    @NotBlank(message = "不能为空")
    private String orderNo;

    @NotBlank(message = "不能为空")
    private String status;

    private String channelTradeNo;

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getChannelTradeNo() {
        return channelTradeNo;
    }

    public void setChannelTradeNo(String channelTradeNo) {
        this.channelTradeNo = channelTradeNo;
    }
}
