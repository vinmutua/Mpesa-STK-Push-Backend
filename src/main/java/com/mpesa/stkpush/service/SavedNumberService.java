package com.mpesa.stkpush.service;

import com.mpesa.stkpush.dto.SavedNumberRequest;
import com.mpesa.stkpush.entity.SavedNumber;
import com.mpesa.stkpush.entity.User;
import com.mpesa.stkpush.repository.SavedNumberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SavedNumberService {

    private final SavedNumberRepository savedNumberRepository;
    private final AuditService auditService;

    public List<SavedNumber> getUserSavedNumbers(User user) {
        return savedNumberRepository.findByUser(user);
    }

    public List<SavedNumber> getUserVerifiedNumbers(User user) {
        return savedNumberRepository.findByUserAndIsVerified(user, true);
    }

    @Transactional
    public SavedNumber addSavedNumber(SavedNumberRequest request, User user) {
        log.info("Adding saved number for user: {}", user.getEmail());

        // Check if already exists
        if (savedNumberRepository.existsByUserAndPhone(user, request.getPhone())) {
            throw new RuntimeException("Phone number already saved");
        }

        // If this should be default, unset other defaults
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            savedNumberRepository.findByUserAndIsDefault(user, true)
                    .ifPresent(existing -> {
                        existing.setIsDefault(false);
                        savedNumberRepository.save(existing);
                    });
        }

        SavedNumber savedNumber = SavedNumber.builder()
                .user(user)
                .label(request.getLabel())
                .phone(request.getPhone())
                .type(request.getType())
                .isDefault(request.getIsDefault() != null ? request.getIsDefault() : false)
                .isVerified(false) // Requires verification
                .build();

        savedNumber = savedNumberRepository.save(savedNumber);

        auditService.log("SavedNumber", savedNumber.getId(), "CREATE", user);

        return savedNumber;
    }

    @Transactional
    public void verifySavedNumber(Long id, User user) {
        SavedNumber savedNumber = savedNumberRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Saved number not found"));

        if (!savedNumber.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        savedNumber.setIsVerified(true);
        savedNumberRepository.save(savedNumber);

        auditService.log("SavedNumber", savedNumber.getId(), "VERIFY", user);
    }

    @Transactional
    public void deleteSavedNumber(Long id, User user) {
        SavedNumber savedNumber = savedNumberRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Saved number not found"));

        if (!savedNumber.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        savedNumberRepository.delete(savedNumber);

        auditService.log("SavedNumber", id, "DELETE", user);
    }
}
