package com.iosid.backend.service;

import com.alipay.api.response.AlipayTradeQueryResponse;
import com.iosid.backend.common.BusinessException;
import com.iosid.backend.config.AppProperties;
import com.iosid.backend.dto.CreateOrderRequest;
import com.iosid.backend.dto.OrderResponse;
import com.iosid.backend.dto.PaymentWebhookRequest;
import com.iosid.backend.model.Order;
import com.iosid.backend.model.OrderStatus;
import com.iosid.backend.repository.OrderRepository;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private static final DateTimeFormatter ORDER_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final OrderRepository orderRepository;
    private final AccessService accessService;
    private final AppProperties appProperties;
    private final AlipayPaymentService alipayPaymentService;

    public OrderService(
            OrderRepository orderRepository,
            AccessService accessService,
            AppProperties appProperties,
            AlipayPaymentService alipayPaymentService
    ) {
        this.orderRepository = orderRepository;
        this.accessService = accessService;
        this.appProperties = appProperties;
        this.alipayPaymentService = alipayPaymentService;
    }

    @Transactional
    public OrderResponse create(Long userId, CreateOrderRequest request) {
        LocalDateTime now = LocalDateTime.now();
        Order order = new Order();
        order.setUserId(userId);
        order.setOrderNo(createOrderNo());
        order.setAmountCents(appProperties.getAccess().getPriceCents());
        order.setStatus(OrderStatus.PENDING);
        order.setPaymentChannel(request.getPaymentChannel());
        order.setCreatedAt(now);
        order.setUpdatedAt(now);

        Order saved = orderRepository.save(order);
        if ("alipay".equalsIgnoreCase(request.getPaymentChannel())) {
            saved.setPaymentQrCode(alipayPaymentService.createPrepayQrCode(saved));
            saved.setUpdatedAt(LocalDateTime.now());
            saved = orderRepository.save(saved);
        }
        return toResponse(saved);
    }

    public OrderResponse get(Long userId, String orderNo) {
        Order order = findByOrderNo(orderNo);
        requireOrderOwner(order, userId);
        return toResponse(order);
    }

    @Transactional
    public OrderResponse queryAlipayAndSync(Long userId, String orderNo) {
        Order order = findByOrderNo(orderNo);
        requireOrderOwner(order, userId);
        if (order.getStatus() == OrderStatus.PAID) {
            return toResponse(order);
        }
        if (!"alipay".equalsIgnoreCase(order.getPaymentChannel())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "该订单不是支付宝订单");
        }

        AlipayTradeQueryResponse response = alipayPaymentService.queryTrade(order);
        String tradeStatus = response.getTradeStatus();
        if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
            return toResponse(markPaid(order, response.getTradeNo()));
        }
        return toResponse(order);
    }

    @Transactional
    public OrderResponse markPaidByWebhook(PaymentWebhookRequest request) {
        Order order = findByOrderNo(request.getOrderNo());
        if ("PAID".equalsIgnoreCase(request.getStatus()) && order.getStatus() != OrderStatus.PAID) {
            return toResponse(markPaid(order, request.getChannelTradeNo()));
        }
        return toResponse(order);
    }

    @Transactional
    public OrderResponse markPaidFromAlipay(String orderNo, String channelTradeNo) {
        Order order = findByOrderNo(orderNo);
        if (order.getStatus() == OrderStatus.PAID) {
            return toResponse(order);
        }
        return toResponse(markPaid(order, channelTradeNo));
    }

    private Order findByOrderNo(String orderNo) {
        return orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "订单不存在"));
    }

    private void requireOrderOwner(Order order, Long userId) {
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "无权查看该订单");
        }
    }

    private String createOrderNo() {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
        return "ID" + LocalDateTime.now().format(ORDER_TIME_FORMAT) + suffix;
    }

    private Order markPaid(Order order, String channelTradeNo) {
        LocalDateTime now = LocalDateTime.now();
        order.setStatus(OrderStatus.PAID);
        order.setChannelTradeNo(channelTradeNo);
        order.setPaidAt(now);
        order.setUpdatedAt(now);
        Order saved = orderRepository.save(order);
        accessService.grantForPaidOrder(saved);
        return saved;
    }

    private OrderResponse toResponse(Order order) {
        String paymentUrl = "alipay".equalsIgnoreCase(order.getPaymentChannel())
                ? order.getPaymentQrCode()
                : "/api/payments/webhook";
        return new OrderResponse(
                order.getOrderNo(),
                order.getAmountCents(),
                order.getStatus().name(),
                order.getPaymentChannel(),
                paymentUrl,
                order.getPaymentQrCode(),
                order.getPaidAt(),
                order.getCreatedAt()
        );
    }
}
