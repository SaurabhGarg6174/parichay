package com.aggarjan.patrika.parichay.modules.payment.controller;

import com.aggarjan.patrika.parichay.core.payload.ApiResponse;
import com.aggarjan.patrika.parichay.modules.payment.dto.PaymentInitiateRequest;
import com.aggarjan.patrika.parichay.modules.payment.dto.PaymentVerifyRequest;
import com.aggarjan.patrika.parichay.modules.payment.model.Payment;
import com.aggarjan.patrika.parichay.modules.payment.service.CashPaymentService;
import com.aggarjan.patrika.parichay.modules.payment.service.CreditCardPaymentService;
import com.aggarjan.patrika.parichay.modules.payment.service.PaymentService;
import com.aggarjan.patrika.parichay.modules.payment.service.UPIPaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final CreditCardPaymentService creditCardPaymentService;
    private final UPIPaymentService upiPaymentService;
    private final CashPaymentService cashPaymentService;

    // --- Unified endpoints ---

    @PostMapping
    public ResponseEntity<ApiResponse<Payment>> initiatePayment(
            @Valid @RequestBody PaymentInitiateRequest request,
            Principal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                paymentService.initiatePayment(request, principal.getName()),
                "Payment initiated successfully"));
    }

    @PostMapping("/{orderId}/verify")
    public ResponseEntity<ApiResponse<Payment>> verifyPayment(
            @PathVariable String orderId,
            @Valid @RequestBody PaymentVerifyRequest request,
            Principal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                paymentService.verifyPayment(orderId, request, principal.getName()),
                "Payment verified and profile activated successfully"));
    }

    // --- Credit Card specific endpoints ---

    @PostMapping("/card/initiate")
    public ResponseEntity<ApiResponse<Payment>> initiateCardPayment(
            @Valid @RequestBody PaymentInitiateRequest request,
            Principal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                creditCardPaymentService.initiatePayment(request, principal.getName()),
                "Credit card payment initiated successfully"));
    }

    @PostMapping("/card/{orderId}/verify")
    public ResponseEntity<ApiResponse<Payment>> verifyCardPayment(
            @PathVariable String orderId,
            @Valid @RequestBody PaymentVerifyRequest request,
            Principal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                creditCardPaymentService.verifyPayment(orderId, request, principal.getName()),
                "Credit card payment verified successfully"));
    }

    // --- UPI specific endpoints ---

    @PostMapping("/upi/initiate")
    public ResponseEntity<ApiResponse<Payment>> initiateUpiPayment(
            @Valid @RequestBody PaymentInitiateRequest request,
            Principal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                upiPaymentService.initiatePayment(request, principal.getName()),
                "UPI payment initiated successfully"));
    }

    @PostMapping("/upi/{orderId}/verify")
    public ResponseEntity<ApiResponse<Payment>> verifyUpiPayment(
            @PathVariable String orderId,
            @Valid @RequestBody PaymentVerifyRequest request,
            Principal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                upiPaymentService.verifyPayment(orderId, request, principal.getName()),
                "UPI payment verified successfully"));
    }

    // --- Cash specific endpoints ---

    @PostMapping("/cash/initiate")
    public ResponseEntity<ApiResponse<Payment>> initiateCashPayment(
            @Valid @RequestBody PaymentInitiateRequest request,
            Principal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                cashPaymentService.initiatePayment(request, principal.getName()),
                "Cash payment initiated. Please present receipt to admin for confirmation."));
    }

    @PostMapping("/cash/{paymentId}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Payment>> approveCashPayment(
            @PathVariable Long paymentId,
            Principal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                cashPaymentService.approveCashPayment(paymentId, principal.getName()),
                "Cash payment approved and profile activated successfully"));
    }

    @PostMapping("/cash/{paymentId}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Payment>> rejectCashPayment(
            @PathVariable Long paymentId,
            @RequestParam(required = false, defaultValue = "Cash payment rejected") String reason,
            Principal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                cashPaymentService.rejectCashPayment(paymentId, principal.getName(), reason),
                "Cash payment rejected successfully"));
    }
}
