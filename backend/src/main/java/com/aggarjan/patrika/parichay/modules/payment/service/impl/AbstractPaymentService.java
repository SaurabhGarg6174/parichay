package com.aggarjan.patrika.parichay.modules.payment.service.impl;

import com.aggarjan.patrika.parichay.core.exception.BadRequestException;
import com.aggarjan.patrika.parichay.core.exception.ResourceNotFoundException;
import com.aggarjan.patrika.parichay.modules.auth.model.User;
import com.aggarjan.patrika.parichay.modules.auth.service.UserService;
import com.aggarjan.patrika.parichay.modules.payment.dto.PaymentInitiateRequest;
import com.aggarjan.patrika.parichay.modules.payment.model.Payment;
import com.aggarjan.patrika.parichay.modules.payment.model.PaymentStatus;
import com.aggarjan.patrika.parichay.modules.payment.repository.PaymentRepo;
import com.aggarjan.patrika.parichay.modules.payment.service.PaymentService;
import com.aggarjan.patrika.parichay.modules.profile.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;

import java.math.BigDecimal;
import java.util.List;

@RequiredArgsConstructor
public abstract class AbstractPaymentService implements PaymentService {

    protected final PaymentRepo paymentRepo;
    protected final UserService userService;
    protected final ProfileService profileService;

    @Value("${payment.allowed-amounts}")
    private List<BigDecimal> allowedAmounts;

    /** The client names the price, so accept only the prices we actually sell, in rupees. */
    protected void validatePrice(PaymentInitiateRequest request) {
        boolean knownAmount = allowedAmounts.stream().anyMatch(a -> a.compareTo(request.amount()) == 0);
        boolean rupees = request.currency() == null || "INR".equals(request.currency());
        if (!knownAmount || !rupees) {
            throw new BadRequestException("Invalid membership amount or currency");
        }
    }

    protected User validateUserAndBioData(String userEmail) {
        User user = userService.getUserByEmailOrThrow(userEmail);
        try {
            profileService.getMyBioData(userEmail);
        } catch (ResourceNotFoundException e) {
            throw new BadRequestException("Please submit your bio-data before making a payment.");
        }
        return user;
    }

    protected Payment validatePaymentOwnership(String orderId, String userEmail) {
        Payment payment = paymentRepo.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment Order not found: " + orderId));

        if (!payment.getUser().getEmail().equals(userEmail)) {
            throw new BadRequestException("Payment does not belong to user");
        }

        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            throw new BadRequestException("Payment already processed");
        }

        return payment;
    }

    protected Payment completePaymentAndActivateProfile(Payment payment, String transactionId, String userEmail) {
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setTransactionId(transactionId);
        Payment saved = paymentRepo.save(payment);

        // AUTOMATICALLY ACTIVATE PROFILE
        profileService.activateProfile(userEmail);
        return saved;
    }
}
