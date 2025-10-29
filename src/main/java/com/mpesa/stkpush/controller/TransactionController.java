package com.mpesa.stkpush.controller;

import com.mpesa.stkpush.dto.TransactionResponse;
import com.mpesa.stkpush.entity.MpesaTransaction;
import com.mpesa.stkpush.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@CrossOrigin(origins = "${cors.allowed-origins}")
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    public ResponseEntity<Page<TransactionResponse>> getTransactions(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Long orderId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        MpesaTransaction.TransactionStatus statusEnum = null;
        if (status != null) {
            try {
                statusEnum = MpesaTransaction.TransactionStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().build();
            }
        }

        Page<TransactionResponse> transactions = transactionService.searchTransactions(
                statusEnum, phone, orderId, pageable);

        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/{txnId}")
    public ResponseEntity<TransactionResponse> getTransaction(@PathVariable String txnId) {
        TransactionResponse transaction = transactionService.getTransactionByTxnId(txnId);
        return ResponseEntity.ok(transaction);
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<TransactionResponse> getTransactionById(@PathVariable Long id) {
        TransactionResponse transaction = transactionService.getTransactionById(id);
        return ResponseEntity.ok(transaction);
    }
}
