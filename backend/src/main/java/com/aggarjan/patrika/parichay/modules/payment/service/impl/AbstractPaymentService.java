package com.aggarjan.patrika.parichay.modules.payment.service.impl;

import com.aggarjan.patrika.parichay.core.exception.BadRequestException;
import com.aggarjan.patrika.parichay.core.exception.ResourceNotFoundException;
import com.aggarjan.patrika.parichay.modules.auth.model.User;
import com.aggarjan.patrika.parichay.modules.auth.service.UserService;
import com.aggarjan.patrika.parichay.modules.payment.dto.PaymentInitiateRequest;
import com.aggarjan.patrika.parichay.modules.payment.model.MembershipPlan;
import com.aggarjan.patrika.parichay.modules.payment.model.Payment;
import com.aggarjan.patrika.parichay.modules.payment.model.PaymentStatus;
import com.aggarjan.patrika.parichay.modules.payment.repository.PaymentRepo;
import com.aggarjan.patrika.parichay.modules.payment.service.PaymentService;
import com.aggarjan.patrika.parichay.modules.profile.service.ProfileService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public abstract class AbstractPaymentService implements PaymentService {

    protected final PaymentRepo paymentRepo;
    protected final UserService userService;
    protected final ProfileService profileService;

    /** The client names the price, so accept only the plans we actually sell, in rupees. */
    protected void validatePrice(PaymentInitiateRequest request) {
        boolean rupees = request.currency() == null || "INR".equals(request.currency());
        if (MembershipPlan.forAmount(request.amount()).isEmpty() || !rupees) {
            throw new BadRequestException("Invalid membership amount or currency");
        }
    }

    protected User validateUserAndBioData(String userEmail) {
        User user = userService.getUserByEmailOrThrow(userEmail);
        try {
            var status = profileService.getMyBioData(userEmail).getMembershipStatus();
            if ("INACTIVE".equals(status.getName())) {
                throw new BadRequestException("Your profile has been deactivated. Please contact support.");
            }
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

        return payment;
    }

    protected Payment completePaymentAndActivateProfile(Payment payment, String transactionId, String userEmail) {
        // The same confirmation can arrive twice; only one of them may add membership days.
        if (paymentRepo.claimSuccess(payment.getId(), PaymentStatus.SUCCESS) == 0) {
            return payment;
        }
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setTransactionId(transactionId);
        Payment saved = paymentRepo.save(payment);

        // AUTOMATICALLY ACTIVATE PROFILE
        // Orders created before plans existed count as the shortest plan.
        MembershipPlan plan = MembershipPlan.forAmount(payment.getAmount()).orElse(MembershipPlan.MONTHLY);
        profileService.activateProfile(userEmail, plan.days());
        return saved;
    }
}
