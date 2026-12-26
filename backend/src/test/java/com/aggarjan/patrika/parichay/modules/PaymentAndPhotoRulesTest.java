package com.aggarjan.patrika.parichay.modules;

import com.aggarjan.patrika.parichay.core.exception.BadRequestException;
import com.aggarjan.patrika.parichay.core.exception.ResourceNotFoundException;
import com.aggarjan.patrika.parichay.modules.auth.service.UserService;
import com.aggarjan.patrika.parichay.modules.payment.dto.PaymentInitiateRequest;
import com.aggarjan.patrika.parichay.modules.payment.dto.PaymentVerifyRequest;
import com.aggarjan.patrika.parichay.modules.payment.model.PaymentMethod;
import com.aggarjan.patrika.parichay.modules.payment.repository.PaymentRepo;
import com.aggarjan.patrika.parichay.modules.payment.service.impl.CashPaymentServiceImpl;
import com.aggarjan.patrika.parichay.modules.profile.model.BioData;
import com.aggarjan.patrika.parichay.modules.profile.model.PhotoRequest;
import com.aggarjan.patrika.parichay.modules.profile.repository.BioDataRepo;
import com.aggarjan.patrika.parichay.modules.profile.repository.PhotoRequestRepo;
import com.aggarjan.patrika.parichay.modules.profile.service.ProfileService;
import com.aggarjan.patrika.parichay.modules.profile.service.impl.ProfileServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PaymentAndPhotoRulesTest {

    private final PaymentRepo paymentRepo = mock(PaymentRepo.class);
    private final ProfileService profileService = mock(ProfileService.class);

    private CashPaymentServiceImpl cashService() {
        var service = new CashPaymentServiceImpl(paymentRepo, mock(UserService.class), profileService);
        ReflectionTestUtils.setField(service, "allowedAmounts",
                List.of(new BigDecimal("300"), new BigDecimal("500"), new BigDecimal("1200")));
        return service;
    }

    @Test
    void memberCannotConfirmOwnCashPayment() {
        assertThrows(BadRequestException.class, () -> cashService()
                .verifyPayment("CASH-1", new PaymentVerifyRequest("x", null), "a@example.test"));
        verifyNoInteractions(profileService);
    }

    @Test
    void unknownPriceOrCurrencyIsRefused() {
        for (var request : List.of(
                new PaymentInitiateRequest(BigDecimal.ONE, "INR", PaymentMethod.CASH),
                new PaymentInitiateRequest(new BigDecimal("1200"), "JPY", PaymentMethod.CASH))) {
            assertThrows(BadRequestException.class,
                    () -> cashService().initiatePayment(request, "a@example.test"));
        }
        verifyNoInteractions(paymentRepo);
    }

    @Test
    void onlyTheOwnerCanAnswerAPhotoRequest() {
        var bioDataRepo = mock(BioDataRepo.class);
        var photoRepo = mock(PhotoRequestRepo.class);
        var constructor = ProfileServiceImpl.class.getDeclaredConstructors()[0];
        Object[] args = Arrays.stream(constructor.getParameterTypes())
                .map(type -> type == BioDataRepo.class ? bioDataRepo
                        : type == PhotoRequestRepo.class ? photoRepo : Mockito.mock(type))
                .toArray();
        ProfileService service;
        try {
            service = (ProfileService) constructor.newInstance(args);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
        var request = PhotoRequest.builder().id(7L).targetBioDataId(1L).build();
        when(photoRepo.findById(7L)).thenReturn(Optional.of(request));
        when(photoRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        var owner = new BioData();
        owner.setId(1L);
        var other = new BioData();
        other.setId(2L);
        when(bioDataRepo.findByUser_Email("owner@example.test")).thenReturn(Optional.of(owner));
        when(bioDataRepo.findByUser_Email("other@example.test")).thenReturn(Optional.of(other));

        assertThrows(ResourceNotFoundException.class,
                () -> service.respondToPhotoRequest(7L, "APPROVED", "other@example.test"));
        assertEquals(PhotoRequest.RequestStatus.PENDING, request.getStatus());

        service.respondToPhotoRequest(7L, "APPROVED", "owner@example.test");
        assertEquals(PhotoRequest.RequestStatus.APPROVED, request.getStatus());
    }
}
