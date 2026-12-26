package com.aggarjan.patrika.parichay.modules;

import com.aggarjan.patrika.parichay.core.exception.BadRequestException;
import com.aggarjan.patrika.parichay.core.exception.ResourceNotFoundException;
import com.aggarjan.patrika.parichay.modules.auth.service.UserService;
import com.aggarjan.patrika.parichay.modules.payment.dto.PaymentInitiateRequest;
import com.aggarjan.patrika.parichay.modules.payment.dto.PaymentVerifyRequest;
import com.aggarjan.patrika.parichay.modules.payment.model.MembershipPlan;
import com.aggarjan.patrika.parichay.modules.payment.model.PaymentMethod;
import com.aggarjan.patrika.parichay.modules.payment.repository.PaymentRepo;
import com.aggarjan.patrika.parichay.modules.payment.service.impl.CashPaymentServiceImpl;
import com.aggarjan.patrika.parichay.modules.profile.model.BioData;
import com.aggarjan.patrika.parichay.modules.profile.model.MembershipStatus;
import com.aggarjan.patrika.parichay.modules.profile.model.PhotoRequest;
import com.aggarjan.patrika.parichay.modules.profile.repository.BioDataRepo;
import com.aggarjan.patrika.parichay.modules.profile.repository.MembershipStatusRepo;
import com.aggarjan.patrika.parichay.modules.profile.repository.PhotoRequestRepo;
import com.aggarjan.patrika.parichay.modules.profile.service.ProfileService;
import com.aggarjan.patrika.parichay.modules.profile.service.impl.ProfileServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PaymentAndPhotoRulesTest {

    private final PaymentRepo paymentRepo = mock(PaymentRepo.class);
    private final ProfileService profileService = mock(ProfileService.class);

    private CashPaymentServiceImpl cashService() {
        return new CashPaymentServiceImpl(paymentRepo, mock(UserService.class), profileService);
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
        ProfileService service = profileServiceWith(bioDataRepo, photoRepo, mock(MembershipStatusRepo.class));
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

    @Test
    void onlyListedPlansAreSold() {
        assertEquals(30, MembershipPlan.forAmount(new BigDecimal("300.00")).orElseThrow().days());
        assertEquals(365, MembershipPlan.forAmount(new BigDecimal("1200")).orElseThrow().days());
        assertTrue(MembershipPlan.forAmount(new BigDecimal("500")).isEmpty());
    }

    @Test
    void renewalAddsToRemainingTimeAndExpiryReturnsToPending() {
        var bioDataRepo = mock(BioDataRepo.class);
        var statusRepo = mock(MembershipStatusRepo.class);
        ProfileService service = profileServiceWith(bioDataRepo, mock(PhotoRequestRepo.class), statusRepo);
        var active = new MembershipStatus();
        var pending = new MembershipStatus();
        when(statusRepo.findByName("ACTIVE")).thenReturn(Optional.of(active));
        when(statusRepo.findByName("PENDING")).thenReturn(Optional.of(pending));
        var member = new BioData();
        var today = LocalDate.now(ZoneId.of("Asia/Kolkata"));
        when(bioDataRepo.findByUser_Email("m@example.test")).thenReturn(Optional.of(member));

        service.activateProfile("m@example.test", 30);
        assertEquals(today.plusDays(30), member.getMembershipExpiresAt());
        service.activateProfile("m@example.test", 365);
        assertEquals(today.plusDays(395), member.getMembershipExpiresAt());

        when(bioDataRepo.findByMembershipStatus_NameAndMembershipExpiresAtLessThanEqual("ACTIVE", today))
                .thenReturn(List.of(member));
        service.expireMemberships();
        assertSame(pending, member.getMembershipStatus());
    }

    @Test
    void hiddenPhotoLinkIsNotSent() {
        var mapper = JsonMapper.builder().build();
        var profile = new BioData();
        profile.setPhotoUrl("/uploads/photo.jpg");

        var allowed = mapper.readTree(mapper.writeValueAsString(profile));
        assertEquals("/uploads/photo.jpg", allowed.get("photoUrl").asString());
        assertTrue(allowed.get("isPhotoAccessible").asBoolean());

        profile.setPhotoAccessible(false);
        String refused = mapper.writeValueAsString(profile);
        assertTrue(mapper.readTree(refused).get("photoUrl").isNull());
        assertTrue(!mapper.readTree(refused).get("isPhotoAccessible").asBoolean());
        assertTrue(!refused.contains("photo.jpg"));
    }

    private static ProfileService profileServiceWith(BioDataRepo bioDataRepo, PhotoRequestRepo photoRepo,
            MembershipStatusRepo statusRepo) {
        var constructor = ProfileServiceImpl.class.getDeclaredConstructors()[0];
        Object[] args = Arrays.stream(constructor.getParameterTypes())
                .map(type -> type == BioDataRepo.class ? bioDataRepo
                        : type == PhotoRequestRepo.class ? photoRepo
                        : type == MembershipStatusRepo.class ? statusRepo : Mockito.mock(type))
                .toArray();
        try {
            return (ProfileService) constructor.newInstance(args);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
