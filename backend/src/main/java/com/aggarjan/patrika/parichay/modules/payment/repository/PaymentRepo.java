package com.aggarjan.patrika.parichay.modules.payment.repository;

import com.aggarjan.patrika.parichay.modules.payment.model.Payment;
import com.aggarjan.patrika.parichay.modules.payment.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepo extends JpaRepository<Payment, Long> {
    List<Payment> findByUser_Id(Long userId);

    Optional<Payment> findByOrderId(String orderId);

    /**
     * Marks the payment successful unless it already is. Returns 1 to the one request that may act on it: a
     * second request waits for the first to finish and then gets 0.
     */
    @Modifying
    @Query("update Payment p set p.status = :success where p.id = :id and p.status <> :success")
    int claimSuccess(Long id, PaymentStatus success);

    List<Payment> findByStatus(PaymentStatus status);
}
