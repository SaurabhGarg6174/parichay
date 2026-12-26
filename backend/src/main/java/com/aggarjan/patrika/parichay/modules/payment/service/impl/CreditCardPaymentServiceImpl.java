package com.aggarjan.patrika.parichay.modules.payment.service.impl;

import com.aggarjan.patrika.parichay.core.exception.BadRequestException;
import com.aggarjan.patrika.parichay.modules.auth.model.User;
import com.aggarjan.patrika.parichay.modules.auth.service.UserService;
import com.aggarjan.patrika.parichay.modules.payment.dto.PaymentInitiateRequest;
import com.aggarjan.patrika.parichay.modules.payment.dto.PaymentVerifyRequest;
import com.aggarjan.patrika.parichay.modules.payment.model.Payment;
import com.aggarjan.patrika.parichay.modules.payment.model.PaymentMethod;
import com.aggarjan.patrika.parichay.modules.payment.model.PaymentStatus;
import com.aggarjan.patrika.parichay.modules.payment.repository.PaymentRepo;
import com.aggarjan.patrika.parichay.modules.payment.service.CreditCardPaymentService;
import com.aggarjan.patrika.parichay.modules.profile.service.ProfileService;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service("creditCardPaymentService")
public class CreditCardPaymentServiceImpl extends AbstractPaymentService implements CreditCardPaymentService {

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    public CreditCardPaymentServiceImpl(PaymentRepo paymentRepo, UserService userService, ProfileService profileService) {
        super(paymentRepo, userService, profileService);
    }

    @Override
    public PaymentMethod getPaymentMethod() {
        return PaymentMethod.CREDIT_CARD;
    }

    @Override
    @Transactional
    public Payment initiatePayment(PaymentInitiateRequest request, String userEmail) {
        validatePrice(request);
        User user = validateUserAndBioData(userEmail);

        try {
            RazorpayClient razorpay = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", request.amount().multiply(new java.math.BigDecimal("100")).intValue());
            orderRequest.put("currency", request.currency() != null ? request.currency() : "INR");
            orderRequest.put("receipt", "card_txn_" + UUID.randomUUID().toString().substring(0, 8));

            Order order = razorpay.orders.create(orderRequest);
            String orderId = order.get("id");

            Payment payment = Payment.builder()
                    .amount(request.amount())
                    .currency(request.currency() != null ? request.currency() : "INR")
                    .status(PaymentStatus.CREATED)
                    .provider("RAZORPAY_CARD")
                    .paymentMethod(PaymentMethod.CREDIT_CARD)
                    .orderId(orderId)
                    .user(user)
                    .build();

            return paymentRepo.save(payment);
        } catch (RazorpayException e) {
            throw new BadRequestException("Failed to initiate Credit Card payment: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Payment verifyPayment(String orderId, PaymentVerifyRequest request, String userEmail) {
        Payment payment = validatePaymentOwnership(orderId, userEmail);
        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            // A repeat of a confirmation that already worked.
            return payment;
        }

        try {
            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", orderId);
            options.put("razorpay_payment_id", request.paymentId());
            options.put("razorpay_signature", request.razorpaySignature());
            boolean isValid = Utils.verifyPaymentSignature(options, razorpayKeySecret);

            if (isValid) {
                return completePaymentAndActivateProfile(payment, request.paymentId(), userEmail);
            } else {
                payment.setStatus(PaymentStatus.FAILED);
                paymentRepo.save(payment);
                throw new BadRequestException("Credit Card payment verification failed");
            }
        } catch (RazorpayException e) {
            throw new BadRequestException("Credit Card payment verification exception: " + e.getMessage());
        }
    }
}
