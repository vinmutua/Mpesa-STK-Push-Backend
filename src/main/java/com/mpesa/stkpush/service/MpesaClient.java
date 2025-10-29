package com.mpesa.stkpush.service;

import com.mpesa.stkpush.config.MpesaConfig;
import com.mpesa.stkpush.dto.MpesaAuthResponse;
import com.mpesa.stkpush.dto.MpesaStkPushRequest;
import com.mpesa.stkpush.dto.MpesaStkPushResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

@Service
@RequiredArgsConstructor
@Slf4j
public class MpesaClient {

    private final MpesaConfig mpesaConfig;
    private final WebClient.Builder webClientBuilder;

    @Cacheable(value = "mpesaToken", unless = "#result == null")
    public String getAccessToken() {
        log.info("Fetching M-Pesa OAuth token");

        String credentials = mpesaConfig.getConsumer().getKey() + ":" +
                            mpesaConfig.getConsumer().getSecret();
        String encodedCredentials = Base64.getEncoder()
                .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));

        WebClient webClient = webClientBuilder
                .baseUrl(mpesaConfig.getApi().getBaseUrl())
                .build();

        try {
            MpesaAuthResponse response = webClient.get()
                    .uri("/oauth/v1/generate?grant_type=client_credentials")
                    .header(HttpHeaders.AUTHORIZATION, "Basic " + encodedCredentials)
                    .retrieve()
                    .bodyToMono(MpesaAuthResponse.class)
                    .block();

            if (response != null && response.getAccessToken() != null) {
                log.info("Successfully obtained M-Pesa access token");
                return response.getAccessToken();
            }

            throw new RuntimeException("Failed to obtain access token");
        } catch (Exception e) {
            log.error("Error getting M-Pesa access token", e);
            throw new RuntimeException("Failed to authenticate with M-Pesa: " + e.getMessage(), e);
        }
    }

    public MpesaStkPushResponse initiateStkPush(String phone, String amount, String accountReference, String transactionDesc) {
        log.info("Initiating STK Push for phone: {}, amount: {}", maskPhone(phone), amount);

        String accessToken = getAccessToken();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String password = generatePassword(timestamp);

        MpesaStkPushRequest request = MpesaStkPushRequest.builder()
                .businessShortCode(mpesaConfig.getShortcode())
                .password(password)
                .timestamp(timestamp)
                .transactionType("CustomerPayBillOnline")
                .amount(amount)
                .partyA(phone)
                .partyB(mpesaConfig.getShortcode())
                .phoneNumber(phone)
                .callBackURL(mpesaConfig.getCallback().getBaseUrl() + "/api/webhooks/mpesa/express")
                .accountReference(accountReference)
                .transactionDesc(transactionDesc)
                .build();

        WebClient webClient = webClientBuilder
                .baseUrl(mpesaConfig.getApi().getBaseUrl())
                .build();

        try {
            MpesaStkPushResponse response = webClient.post()
                    .uri("/mpesa/stkpush/v1/processrequest")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(MpesaStkPushResponse.class)
                    .block();

            log.info("STK Push initiated successfully. MerchantRequestID: {}",
                    response != null ? response.getMerchantRequestID() : "null");
            return response;
        } catch (Exception e) {
            log.error("Error initiating STK Push", e);
            throw new RuntimeException("Failed to initiate STK Push: " + e.getMessage(), e);
        }
    }

    private String generatePassword(String timestamp) {
        String rawPassword = mpesaConfig.getShortcode() +
                            mpesaConfig.getPasskey() +
                            timestamp;
        return Base64.getEncoder().encodeToString(rawPassword.getBytes(StandardCharsets.UTF_8));
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 4) return phone;
        return phone.substring(0, 4) + "****" + phone.substring(phone.length() - 3);
    }
}
