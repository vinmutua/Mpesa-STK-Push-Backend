package com.mpesa.stkpush.service;

import com.mpesa.stkpush.entity.AuditLog;
import com.mpesa.stkpush.entity.User;
import com.mpesa.stkpush.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Async
    public void log(String entityType, Long entityId, String action, User performedBy) {
        log(entityType, entityId, action, performedBy, null, null);
    }

    @Async
    public void log(String entityType, Long entityId, String action, User performedBy,
                    Map<String, Object> metadata, String reason) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .entityType(entityType)
                    .entityId(entityId)
                    .action(action)
                    .performedBy(performedBy)
                    .metadata(metadata)
                    .reason(reason)
                    .build();

            auditLogRepository.save(auditLog);
            log.debug("Audit log created: {} {} on {}:{}", action, performedBy.getEmail(), entityType, entityId);
        } catch (Exception e) {
            log.error("Failed to create audit log", e);
        }
    }
}
