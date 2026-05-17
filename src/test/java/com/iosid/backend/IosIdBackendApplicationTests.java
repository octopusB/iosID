package com.iosid.backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class IosIdBackendApplicationTests {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void paidOrderGrantsCredentialAccess() throws Exception {
        String token = login();

        JsonNode beforeAccess = getJson("/api/access/current", token);
        assertThat(beforeAccess.at("/data/hasValidAccess").asBoolean()).isFalse();

        JsonNode order = postJson("/api/orders", token, body("paymentChannel", "mock"));
        String orderNo = order.at("/data/orderNo").asText();
        assertThat(orderNo).startsWith("ID");

        Map<String, String> webhook = new HashMap<String, String>();
        webhook.put("orderNo", orderNo);
        webhook.put("status", "PAID");
        webhook.put("channelTradeNo", "mock-trade-no");
        JsonNode paid = postJson("/api/payments/webhook", null, webhook);
        assertThat(paid.at("/data/status").asText()).isEqualTo("PAID");

        JsonNode afterAccess = getJson("/api/access/current", token);
        assertThat(afterAccess.at("/data/hasValidAccess").asBoolean()).isTrue();

        JsonNode list = getJson("/api/apple-accounts", token);
        assertThat(list.at("/data/items").size()).isGreaterThanOrEqualTo(4);
        assertThat(list.at("/data/items/0/emailMasked").asText()).contains("*****@");

        JsonNode credential = getJson("/api/apple-accounts/1/credential", token);
        assertThat(credential.at("/data/email").asText()).isEqualTo("demo-us-store01@example.com");
        assertThat(credential.at("/data/password").asText()).isEqualTo("Aa001166");
    }

    private String login() throws Exception {
        Map<String, String> payload = new HashMap<String, String>();
        payload.put("account", "13800000000");
        payload.put("password", "test123456");
        JsonNode login = postJson("/api/auth/login", null, payload);
        return login.at("/data/token").asText();
    }

    private JsonNode getJson(String path, String token) throws Exception {
        HttpHeaders headers = headers(token);
        ResponseEntity<String> response = restTemplate.exchange(path, HttpMethod.GET, new HttpEntity<Void>(headers), String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return objectMapper.readTree(response.getBody());
    }

    private JsonNode postJson(String path, String token, Map<String, String> body) throws Exception {
        HttpHeaders headers = headers(token);
        ResponseEntity<String> response = restTemplate.postForEntity(path, new HttpEntity<Map<String, String>>(body, headers), String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return objectMapper.readTree(response.getBody());
    }

    private HttpHeaders headers(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (token != null) {
            headers.setBearerAuth(token);
        }
        return headers;
    }

    private Map<String, String> body(String key, String value) {
        Map<String, String> body = new HashMap<String, String>();
        body.put(key, value);
        return body;
    }
}
