package com.aggarjan.patrika.parichay.modules.profile;

import com.aggarjan.patrika.parichay.core.exception.BadRequestException;
import com.aggarjan.patrika.parichay.modules.profile.service.impl.ProfileServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AgeRuleTest {

    private final LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));

    private void check(LocalDate dob) {
        ReflectionTestUtils.invokeMethod(ProfileServiceImpl.class, "requireAdult", dob);
    }

    @Test
    void acceptsFromTheEighteenthBirthday() {
        assertDoesNotThrow(() -> check(today.minusYears(18)));
    }

    @Test
    void refusesTheDayBefore() {
        assertThrows(BadRequestException.class, () -> check(today.minusYears(18).plusDays(1)));
    }
}
