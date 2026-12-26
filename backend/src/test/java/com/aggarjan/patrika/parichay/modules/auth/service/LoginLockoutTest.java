package com.aggarjan.patrika.parichay.modules.auth.service;

import com.aggarjan.patrika.parichay.modules.auth.dto.AuthenticationRequest;
import com.aggarjan.patrika.parichay.modules.auth.dto.ResetPasswordRequest;
import com.aggarjan.patrika.parichay.modules.auth.model.PasswordResetToken;
import com.aggarjan.patrika.parichay.modules.auth.model.User;
import com.aggarjan.patrika.parichay.modules.auth.repository.PasswordResetTokenRepository;
import com.aggarjan.patrika.parichay.modules.auth.repository.UserRepository;
import com.aggarjan.patrika.parichay.modules.auth.service.impl.AuthenticationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginLockoutTest {

    @Mock UserRepository users;
    @Mock PasswordResetTokenRepository resetTokens;
    @Mock PasswordEncoder passwordEncoder;
    @Mock RefreshTokenService refreshTokens;
    @Mock AuthenticationManager authenticationManager;
    @Mock PasswordResetToken token;
    @InjectMocks AuthenticationServiceImpl service;

    private static User lockedUser(LocalDateTime until) {
        User user = new User();
        user.setFailedLoginAttempts(5);
        user.setLockedUntil(until);
        return user;
    }

    @Test
    void oneWrongPasswordAfterTheLockEndsDoesNotLockAgain() {
        User user = lockedUser(LocalDateTime.now().minusMinutes(1));
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("no"));
        when(users.findByEmail("a@example.test")).thenReturn(Optional.of(user));

        assertThrows(BadCredentialsException.class,
                () -> service.authenticate(new AuthenticationRequest("a@example.test", "wrong")));

        assertEquals(1, user.getFailedLoginAttempts());
        assertNull(user.getLockedUntil());
    }

    @Test
    void resettingThePasswordUnlocksTheAccount() {
        User user = lockedUser(LocalDateTime.now().plusMinutes(10));
        when(resetTokens.findByToken("t")).thenReturn(Optional.of(token));
        when(token.getUser()).thenReturn(user);

        service.resetPassword(new ResetPasswordRequest("t", "new-pass-123", "new-pass-123"));

        assertEquals(0, user.getFailedLoginAttempts());
        assertNull(user.getLockedUntil());
    }
}
