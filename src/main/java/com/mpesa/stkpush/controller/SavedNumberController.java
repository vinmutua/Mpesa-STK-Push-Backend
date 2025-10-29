package com.mpesa.stkpush.controller;

import com.mpesa.stkpush.dto.SavedNumberRequest;
import com.mpesa.stkpush.entity.SavedNumber;
import com.mpesa.stkpush.entity.User;
import com.mpesa.stkpush.service.SavedNumberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/saved-numbers")
@RequiredArgsConstructor
@CrossOrigin(origins = "${cors.allowed-origins}")
public class SavedNumberController {

    private final SavedNumberService savedNumberService;

    @GetMapping
    public ResponseEntity<List<SavedNumber>> getSavedNumbers(@AuthenticationPrincipal User user) {
        List<SavedNumber> savedNumbers = savedNumberService.getUserSavedNumbers(user);
        return ResponseEntity.ok(savedNumbers);
    }

    @GetMapping("/verified")
    public ResponseEntity<List<SavedNumber>> getVerifiedNumbers(@AuthenticationPrincipal User user) {
        List<SavedNumber> savedNumbers = savedNumberService.getUserVerifiedNumbers(user);
        return ResponseEntity.ok(savedNumbers);
    }

    @PostMapping
    public ResponseEntity<SavedNumber> addSavedNumber(
            @Valid @RequestBody SavedNumberRequest request,
            @AuthenticationPrincipal User user) {
        SavedNumber savedNumber = savedNumberService.addSavedNumber(request, user);
        return ResponseEntity.ok(savedNumber);
    }

    @PutMapping("/{id}/verify")
    public ResponseEntity<Void> verifySavedNumber(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {
        savedNumberService.verifySavedNumber(id, user);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSavedNumber(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {
        savedNumberService.deleteSavedNumber(id, user);
        return ResponseEntity.noContent().build();
    }
}
