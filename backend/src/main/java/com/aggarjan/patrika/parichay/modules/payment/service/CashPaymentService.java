package com.aggarjan.patrika.parichay.modules.payment.service;

import com.aggarjan.patrika.parichay.modules.payment.model.Payment;

public interface CashPaymentService extends PaymentService {

    Payment approveCashPayment(Long paymentId, String adminEmail);

    Payment rejectCashPayment(Long paymentId, String adminEmail, String reason);
}
