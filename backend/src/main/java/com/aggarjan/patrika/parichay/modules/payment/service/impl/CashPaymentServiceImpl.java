package com.aggarjan.patrika.parichay.modules.payment.service.impl;

import com.aggarjan.patrika.parichay.core.exception.BadRequestException;
import com.aggarjan.patrika.parichay.core.exception.ResourceNotFoundException;
import com.aggarjan.patrika.parichay.modules.auth.model.User;
import com.aggarjan.patrika.parichay.modules.auth.service.UserService;
import com.aggarjan.patrika.parichay.modules.payment.dto.PaymentInitiateRequest;
import com.aggarjan.patrika.parichay.modules.payment.dto.PaymentVerifyRequest;
import com.aggarjan.patrika.parichay.modules.payment.model.Payment;
import com.aggarjan.patrika.parichay.modules.payment.model.PaymentMethod;
import com.aggarjan.patrika.parichay.modules.payment.model.PaymentStatus;
import com.aggarjan.patrika.parichay.modules.payment.repository.PaymentRepo;
import com.aggarjan.patrika.parichay.modules.payment.service.CashPaymentService;
import com.aggarjan.patrika.parichay.modules.profile.service.ProfileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service("cashPaymentService")
public class CashPaymentServiceImpl extends AbstractPaymentService implements CashPaymentService {

    public CashPaymentServiceImpl(PaymentRepo paymentRepo, UserService userService, ProfileService profileService) {
        super(paymentRepo, userService, profileService);
    }

    @Override
    public PaymentMethod getPaymentMethod() {
        return PaymentMethod.CASH;
    }

    @Override
    @Transactional
    public Payment initiatePayment(PaymentInitiateRequest request, String userEmail) {
        User user = validateUserAndBioData(userEmail);

        String cashReceiptNumber = "CASH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Payment payment = Payment.builder()
                .amount(request.amount())
                .currency(request.currency() != null ? request.currency() : "INR")
                .status(PaymentStatus.Processing)
                .provider("CASH")
                .paymentMethod(PaymentMethod.CASH)
                .orderId(cashReceiptNumber)
                .transactionId(cashReceiptNumber)
                .user(user)
                .build();

        return paymentRepo.save(payment);
    }

    @Override
    @Transactional
    public Payment verifyPayment(String orderId, PaymentVerifyRequest request, String userEmail) {
        Payment payment = validatePaymentOwnership(orderId, userEmail);
        String txnId = (request != null && request.paymentId() != null && !request.paymentId().isBlank())
                ? request.paymentId()
                : payment.getOrderId();

        return completePaymentAndActivateProfile(payment, txnId, userEmail);
    }

    @Override
    @Transactional
    public Payment approveCashPayment(Long paymentId, String adminEmail) {
        Payment payment = paymentRepo.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));

        if (payment.getPaymentMethod() != PaymentMethod.CASH) {
            throw new BadRequestException("Payment is not a cash payment");
        }

        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            throw new BadRequestException("Cash payment is already approved and processed");
        }

        String txnId = payment.getTransactionId() != null ? payment.getTransactionId() : "CASH-ACK-" + payment.getId();
        return completePaymentAndActivateProfile(payment, txnId, payment.getUser().getEmail());
    }

    @Override
    @Transactional
    public Payment rejectCashPayment(Long paymentId, String adminEmail, String reason) {
        Payment payment = paymentRepo.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));

        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            throw new BadRequestException("Cannot reject an already approved payment");
        }

        payment.setStatus(PaymentStatus.FAILED);
        return paymentRepo.save(payment);
    }
}
