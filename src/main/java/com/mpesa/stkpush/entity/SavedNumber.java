package com.mpesa.stkpush.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "saved_numbers", indexes = {
    @Index(name = "idx_saved_number_user", columnList = "user_id"),
    @Index(name = "idx_saved_number_phone", columnList = "phone")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SavedNumber extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, length = 50)
    private String label;

    @Column(nullable = false, length = 20)
    private String phone; // E.164 format

    @Column(name = "is_default", nullable = false)
    @Builder.Default
    private Boolean isDefault = false;

    @Column(name = "is_verified", nullable = false)
    @Builder.Default
    private Boolean isVerified = false;

    @Column(length = 50)
    private String type; // PRIMARY, WORK, RECURRING
}
