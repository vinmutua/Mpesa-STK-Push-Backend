package com.mpesa.stkpush.repository;

import com.mpesa.stkpush.entity.SavedNumber;
import com.mpesa.stkpush.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SavedNumberRepository extends JpaRepository<SavedNumber, Long> {
    List<SavedNumber> findByUser(User user);
    List<SavedNumber> findByUserAndIsVerified(User user, Boolean isVerified);
    Optional<SavedNumber> findByUserAndIsDefault(User user, Boolean isDefault);
    boolean existsByUserAndPhone(User user, String phone);
}
