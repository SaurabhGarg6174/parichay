package com.aggarjan.patrika.parichay.modules.auth.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EmailServiceTest {

    @Test
    void buildsTheBrevoRequest() {
        var request = new EmailService("test-key", "from@example.test")
                .passwordResetRequest("to@example.test", "https://example.test/reset-password?token=abc");

        assertEquals("https://api.brevo.com/v3/smtp/email", request.uri().toString());
        assertEquals("POST", request.method());
        assertEquals("test-key", request.headers().firstValue("api-key").orElseThrow());
        assertEquals(true, request.bodyPublisher().orElseThrow().contentLength() > 0);
    }
}
