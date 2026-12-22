package com.example.backend.client;

import com.example.backend.model.dto.payment.TossConfirmRequestDto;
import com.example.backend.model.dto.payment.TossConfirmResponseDto;
import com.example.backend.model.dto.payment.TossErrorResponseDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class TossPaymentsClient {

    private static final String BASE_URL = "https://api.tosspayments.com";
    private static final String CONFIRM_PATH = "/v1/payments/confirm";

    private final RestClient restClient;
    private final boolean keyConfigured;

    public TossPaymentsClient(
            @Value("${toss.payments.secret-key}") String secretKey
    ) {
        this.keyConfigured = !secretKey.isBlank(); // 토스 인증 방식 : 시크릿키 -> base64로 인코딩
        String encoded = Base64.getEncoder()
                .encodeToString((secretKey + ":").getBytes(StandardCharsets.UTF_8));
        this.restClient = RestClient.builder()
                .baseUrl(BASE_URL)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Basic " + encoded) // 인증헤더
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    // 결제 승인 요청(토스 응답)
    public TossConfirmResponseDto confirm(String paymentKey, String orderId, int amount) {
        if (!keyConfigured) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "결제 키가 설정되지 않았습니다.");
        }
        try {
            return restClient.post()
                    .uri(CONFIRM_PATH)
                    .body(new TossConfirmRequestDto(paymentKey, orderId, amount))
                    .retrieve()
                    .body(TossConfirmResponseDto.class);
        } catch (RestClientResponseException e) {
            // 토스가 실패할 경우 -> 사용자에게 메세지 전달
            TossErrorResponseDto error = e.getResponseBodyAs(TossErrorResponseDto.class);
            String reason = (error != null) ? error.message() : "결제 승인에 실패했습니다.";
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, reason);
        }
    }
}
