package com.aggarjan.patrika.parichay.modules.notification.service;

import com.aggarjan.patrika.parichay.modules.auth.model.User;
import com.aggarjan.patrika.parichay.modules.auth.service.EmailService;
import com.aggarjan.patrika.parichay.modules.notification.model.Notification;
import com.aggarjan.patrika.parichay.modules.notification.repository.NotificationRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    public record Item(Long id, String title, String message, String link, boolean seen, LocalDateTime createdAt) {
    }

    public record Feed(List<Item> items, long unread) {
    }

    private final NotificationRepo notifications;
    private final EmailService emailService;

    @Value("${app.frontend.base-url}")
    private String frontendBaseUrl;

    /** Records it for the app and mails it. */
    @Transactional
    public void notify(User user, String title, String message, String link) {
        notifications.save(new Notification(user, title, message, link));
        emailService.send(user.getEmail(), title, message + "\n\nSee it here: " + frontendBaseUrl + link);
    }

    @Transactional(readOnly = true)
    public Feed feed(String email) {
        var items = notifications.findTop30ByUser_EmailOrderByIdDesc(email).stream()
                .map(n -> new Item(n.getId(), n.getTitle(), n.getMessage(), n.getLink(), n.isSeen(), n.getCreatedAt()))
                .toList();
        return new Feed(items, notifications.countByUser_EmailAndSeenFalse(email));
    }

    @Transactional
    public void delete(Long id, String email) {
        notifications.deleteOne(id, email);
    }

    @Transactional
    public void clear(String email) {
        notifications.deleteAllFor(email);
    }

    @Transactional
    public void markAllSeen(String email) {
        notifications.markAllSeen(email);
    }
}
