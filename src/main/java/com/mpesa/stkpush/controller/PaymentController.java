package com.mpesa.stkpush.controller;

import com.mpesa.stkpush.dto.StkPushRequest;
import com.mpesa.stkpush.dto.StkPushResponse;
import com.mpesa.stkpush.entity.User;
import com.mpesa.stkpush.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@CrossOrigin(origins = "${cors.allowed-origins}")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/stk")
    public ResponseEntity<StkPushResponse> initiateStkPush(
            @Valid @RequestBody StkPushRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @AuthenticationPrincipal User user) {

        if (idempotencyKey != null) {
            request.setIdempotencyKey(idempotencyKey);
        }

        StkPushResponse response = paymentService.initiateStkPush(request, user);
        return ResponseEntity.ok(response);
    }
}
