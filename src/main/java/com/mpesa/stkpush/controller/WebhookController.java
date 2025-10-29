package com.mpesa.stkpush.controller;

import com.mpesa.stkpush.dto.MpesaCallbackRequest;
import com.mpesa.stkpush.service.WebhookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
@Slf4j
public class WebhookController {

    private final WebhookService webhookService;

    @PostMapping("/mpesa/express")
    public ResponseEntity<String> handleMpesaCallback(@RequestBody MpesaCallbackRequest callback) {
        log.info("Received M-Pesa callback");

        try {
            webhookService.handleMpesaCallback(callback);
            return ResponseEntity.ok("Success");
        } catch (Exception e) {
            log.error("Error processing webhook", e);
            // Return 200 anyway to prevent retries
            return ResponseEntity.ok("Acknowledged");
        }
    }
}
