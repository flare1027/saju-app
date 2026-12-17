package com.saju.app.payment;

import com.saju.app.common.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

/** 토스페이먼츠 결제 승인 API 호출 */
@Component
public class TossPaymentsClient {

    private final RestClient restClient;
    private final String confirmUrl;

    public TossPaymentsClient(@Value("${toss.secret-key}") String secretKey,
                              @Value("${toss.confirm-url}") String confirmUrl) {
        // 인증: "시크릿키:" (끝에 콜론)를 Base64 인코딩해 Basic 헤더로 보낸다
        String basic = Base64.getEncoder()
                .encodeToString((secretKey + ":").getBytes(StandardCharsets.UTF_8));
        this.restClient = RestClient.builder()
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Basic " + basic)
                .build();
        this.confirmUrl = confirmUrl;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> confirm(String paymentKey, String orderId, long amount) {
        try {
            return restClient.post()
                    .uri(confirmUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("paymentKey", paymentKey, "orderId", orderId, "amount", amount))
                    .retrieve()
                    .body(Map.class);
        } catch (RestClientResponseException e) {
            // 토스가 돌려준 {code, message}를 그대로 전달
            Map<String, Object> err = e.getResponseBodyAs(Map.class);
            String code = err != null ? String.valueOf(err.get("code")) : "TOSS_ERROR";
            String message = err != null ? String.valueOf(err.get("message")) : "결제 승인에 실패했어요.";
            throw new ApiException(HttpStatus.BAD_REQUEST, code, message);
        }
    }
}
