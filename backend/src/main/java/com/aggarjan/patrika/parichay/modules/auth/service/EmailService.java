package com.aggarjan.patrika.parichay.modules.auth.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Sends mail through Brevo's web API. SMTP is not an option: free hosts such as Render block its ports.
 */
@Service
@Slf4j
public class EmailService {

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final JsonMapper json = JsonMapper.builder().build();
    private final String apiKey;
    private final String from;

    public EmailService(@Value("${app.mail.brevo-api-key}") String apiKey, @Value("${app.mail.from}") String from) {
        this.apiKey = apiKey;
        this.from = from;
    }

    public void sendPasswordReset(String to, String resetLink) {
        if (apiKey.isBlank() || from.isBlank()) {
            // Local development without a mail account.
            log.warn("Email is not configured. Password reset link for {}: {}", to, resetLink);
            return;
        }
        // In the background, so the response takes as long for an unknown address as for a real one.
        http.sendAsync(passwordResetRequest(to, resetLink), HttpResponse.BodyHandlers.ofString())
                .whenComplete((response, error) -> {
                    if (error != null) {
                        log.error("Password reset mail could not be sent", error);
                    } else if (response.statusCode() >= 300) {
                        log.error("Password reset mail refused: {} {}", response.statusCode(), response.body());
                    }
                });
    }

    /** Sends a notification. A failure is logged and never affects the caller. */
    public void send(String to, String subject, String text) {
        if (apiKey.isBlank() || from.isBlank()) {
            log.warn("Email is not configured. Not sent: {}", subject);
            return;
        }
        http.sendAsync(request(to, subject, text), HttpResponse.BodyHandlers.ofString())
                .whenComplete((response, error) -> {
                    if (error != null) {
                        log.error("Mail could not be sent: {}", subject, error);
                    } else if (response.statusCode() >= 300) {
                        log.error("Mail refused: {} {}", response.statusCode(), response.body());
                    }
                });
    }

    HttpRequest passwordResetRequest(String to, String resetLink) {
        return request(to, "Reset your Parichay password",
                "Use this link to set a new password:\n\n" + resetLink
                        + "\n\nThe link works for 1 hour. If you did not ask for this, ignore this mail.");
    }

    private HttpRequest request(String to, String subject, String text) {
        var body = Map.of(
                "sender", Map.of("name", "Parichay", "email", from),
                "to", List.of(Map.of("email", to)),
                "subject", subject,
                "textContent", text);
        return HttpRequest.newBuilder(URI.create("https://api.brevo.com/v3/smtp/email"))
                .timeout(Duration.ofSeconds(20))
                .header("api-key", apiKey)
                .header("content-type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)))
                .build();
    }
}
