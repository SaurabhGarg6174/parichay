package com.aggarjan.patrika.parichay.modules.payment.service.impl;

import com.aggarjan.patrika.parichay.modules.payment.dto.PaymentInitiateRequest;
import com.aggarjan.patrika.parichay.modules.payment.dto.PaymentVerifyRequest;
import com.aggarjan.patrika.parichay.modules.payment.model.Payment;
import com.aggarjan.patrika.parichay.modules.payment.model.PaymentMethod;
import com.aggarjan.patrika.parichay.modules.payment.service.PaymentService;
import com.aggarjan.patrika.parichay.modules.payment.service.PaymentServiceFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service("paymentService")
@Primary
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentServiceFactory paymentServiceFactory;

    @Override
    public PaymentMethod getPaymentMethod() {
        return null; // Common router/dispatcher
    }

    @Override
    public Payment initiatePayment(PaymentInitiateRequest request, String userEmail) {
        PaymentMethod method = request.paymentMethod();
        PaymentService service = paymentServiceFactory.getService(method);
        return service.initiatePayment(request, userEmail);
    }

    @Override
    public Payment verifyPayment(String orderId, PaymentVerifyRequest request, String userEmail) {
        PaymentService service = paymentServiceFactory.getServiceForOrder(orderId);
        return service.verifyPayment(orderId, request, userEmail);
    }
}
