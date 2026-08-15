package com.aggarjan.patrika.parichay.modules.payment.service;

import com.aggarjan.patrika.parichay.core.exception.BadRequestException;
import com.aggarjan.patrika.parichay.core.exception.ResourceNotFoundException;
import com.aggarjan.patrika.parichay.modules.payment.model.Payment;
import com.aggarjan.patrika.parichay.modules.payment.model.PaymentMethod;
import com.aggarjan.patrika.parichay.modules.payment.repository.PaymentRepo;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class PaymentServiceFactory {

    private final Map<PaymentMethod, PaymentService> services;
    private final PaymentRepo paymentRepo;

    public PaymentServiceFactory(List<PaymentService> paymentServices, PaymentRepo paymentRepo) {
        this.paymentRepo = paymentRepo;
        this.services = paymentServices.stream()
                .filter(s -> s.getPaymentMethod() != null)
                .collect(Collectors.toMap(PaymentService::getPaymentMethod, Function.identity(), (existing, replacing) -> existing));
    }

    public PaymentService getService(PaymentMethod method) {
        if (method == null) {
            // Default to Credit Card / Online payment if not explicitly given
            return services.getOrDefault(PaymentMethod.CREDIT_CARD, services.get(PaymentMethod.UPI));
        }

        PaymentService service = services.get(method);
        if (service == null) {
            throw new BadRequestException("Unsupported payment method: " + method);
        }
        return service;
    }

    public PaymentService getServiceForOrder(String orderId) {
        Payment payment = paymentRepo.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment Order not found: " + orderId));

        PaymentMethod method = payment.getPaymentMethod();
        if (method == null) {
            // Fallback for existing legacy records
            return services.getOrDefault(PaymentMethod.CREDIT_CARD, services.get(PaymentMethod.UPI));
        }
        return getService(method);
    }
}
