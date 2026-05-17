package com.iosid.backend.service;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradePrecreateModel;
import com.alipay.api.domain.AlipayTradeQueryModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePrecreateRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradePrecreateResponse;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.iosid.backend.common.BusinessException;
import com.iosid.backend.model.AlipayConfig;
import com.iosid.backend.model.Order;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AlipayPaymentService {

    private static final String FORMAT = "json";
    private static final String CHARSET = "UTF-8";

    private final AlipayConfigService alipayConfigService;

    public AlipayPaymentService(AlipayConfigService alipayConfigService) {
        this.alipayConfigService = alipayConfigService;
    }

    public String createPrepayQrCode(Order order) {
        AlipayConfig config = alipayConfigService.currentRequired();
        try {
            AlipayTradePrecreateRequest request = new AlipayTradePrecreateRequest();
            if (StringUtils.hasText(config.getNotifyUrl())) {
                request.setNotifyUrl(config.getNotifyUrl());
            }

            AlipayTradePrecreateModel model = new AlipayTradePrecreateModel();
            model.setOutTradeNo(order.getOrderNo());
            model.setSubject("Apple ID 账号查看权限");
            model.setTotalAmount(toYuan(order.getAmountCents()));
            model.setTimeoutExpress("10m");
            request.setBizModel(model);

            AlipayTradePrecreateResponse response = client(config).execute(request);
            if (!response.isSuccess()) {
                throw new BusinessException("支付宝预下单失败：" + response.getSubMsg());
            }
            return response.getQrCode();
        } catch (AlipayApiException ex) {
            throw new BusinessException("支付宝接口调用失败：" + ex.getMessage());
        }
    }

    public AlipayTradeQueryResponse queryTrade(Order order) {
        AlipayConfig config = alipayConfigService.currentRequired();
        try {
            AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
            AlipayTradeQueryModel model = new AlipayTradeQueryModel();
            model.setOutTradeNo(order.getOrderNo());
            request.setBizModel(model);

            AlipayTradeQueryResponse response = client(config).execute(request);
            if (!response.isSuccess()) {
                throw new BusinessException("支付宝订单查询失败：" + response.getSubMsg());
            }
            return response;
        } catch (AlipayApiException ex) {
            throw new BusinessException("支付宝订单查询接口调用失败：" + ex.getMessage());
        }
    }

    public boolean verifyNotify(HttpServletRequest request) {
        AlipayConfig config = alipayConfigService.currentRequired();
        Map<String, String> params = extractParams(request);
        try {
            return AlipaySignature.rsaCheckV1(
                    params,
                    config.getAlipayPublicKey(),
                    CHARSET,
                    StringUtils.hasText(config.getSignType()) ? config.getSignType() : "RSA2"
            );
        } catch (AlipayApiException ex) {
            throw new BusinessException("支付宝回调验签失败：" + ex.getMessage());
        }
    }

    public Map<String, String> extractParams(HttpServletRequest request) {
        Map<String, String> params = new HashMap<String, String>();
        for (Map.Entry<String, String[]> entry : request.getParameterMap().entrySet()) {
            String[] values = entry.getValue();
            if (values != null && values.length > 0) {
                params.put(entry.getKey(), values[0]);
            }
        }
        return params;
    }

    private AlipayClient client(AlipayConfig config) {
        return new DefaultAlipayClient(
                config.getGatewayUrl(),
                config.getAppId(),
                alipayConfigService.decryptPrivateKey(config),
                FORMAT,
                CHARSET,
                config.getAlipayPublicKey(),
                StringUtils.hasText(config.getSignType()) ? config.getSignType() : "RSA2"
        );
    }

    private String toYuan(Integer amountCents) {
        return BigDecimal.valueOf(amountCents).divide(BigDecimal.valueOf(100)).toPlainString();
    }
}
