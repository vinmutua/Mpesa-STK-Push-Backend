package com.mpesa.stkpush.repository;

import com.mpesa.stkpush.entity.MpesaTransaction;
import com.mpesa.stkpush.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MpesaTransactionRepository extends JpaRepository<MpesaTransaction, Long> {

    Optional<MpesaTransaction> findByTxnId(String txnId);

    Optional<MpesaTransaction> findByCheckoutRequestId(String checkoutRequestId);

    Optional<MpesaTransaction> findByMerchantRequestId(String merchantRequestId);

    Optional<MpesaTransaction> findByIdempotencyKey(String idempotencyKey);

    List<MpesaTransaction> findByOrder(Order order);

    List<MpesaTransaction> findByStatus(MpesaTransaction.TransactionStatus status);

    @Query("SELECT t FROM MpesaTransaction t WHERE t.status = :status AND t.requestTimestamp < :threshold")
    List<MpesaTransaction> findStaleTransactions(
        @Param("status") MpesaTransaction.TransactionStatus status,
        @Param("threshold") LocalDateTime threshold
    );

    @Query("SELECT t FROM MpesaTransaction t WHERE t.phone = :phone OR " +
           "(t.savedNumber.phone = :phone) ORDER BY t.createdAt DESC")
    Page<MpesaTransaction> findByPhone(@Param("phone") String phone, Pageable pageable);

    @Query("SELECT t FROM MpesaTransaction t WHERE " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:phone IS NULL OR t.phone LIKE %:phone%) AND " +
           "(:orderId IS NULL OR t.order.id = :orderId)")
    Page<MpesaTransaction> searchTransactions(
        @Param("status") MpesaTransaction.TransactionStatus status,
        @Param("phone") String phone,
        @Param("orderId") Long orderId,
        Pageable pageable
    );
}
