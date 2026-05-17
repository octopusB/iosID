package com.iosid.backend.dto;

import java.time.LocalDateTime;

public class OrderResponse {

    private String orderNo;
    private Integer amountCents;
    private String status;
    private String paymentChannel;
    private String paymentUrl;
    private String qrCode;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;

    public OrderResponse(String orderNo, Integer amountCents, String status, String paymentChannel, String paymentUrl, String qrCode, LocalDateTime paidAt, LocalDateTime createdAt) {
        this.orderNo = orderNo;
        this.amountCents = amountCents;
        this.status = status;
        this.paymentChannel = paymentChannel;
        this.paymentUrl = paymentUrl;
        this.qrCode = qrCode;
        this.paidAt = paidAt;
        this.createdAt = createdAt;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public Integer getAmountCents() {
        return amountCents;
    }

    public String getStatus() {
        return status;
    }

    public String getPaymentChannel() {
        return paymentChannel;
    }

    public String getPaymentUrl() {
        return paymentUrl;
    }

    public String getQrCode() {
        return qrCode;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
