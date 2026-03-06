package com.comp5348.practice9.group5.store.repository;

import com.comp5348.practice9.group5.store.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByOrderId(long orderId);
    Optional<Payment> findByTransactionRecordId(long transactionRecordId);
    Optional<Payment> findByIdAndOrder_IdAndOrder_User_Id(Long paymentId, Long orderId, Long userId);
}
