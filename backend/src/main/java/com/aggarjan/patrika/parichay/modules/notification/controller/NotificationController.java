package com.aggarjan.patrika.parichay.modules.notification.controller;

import com.aggarjan.patrika.parichay.core.payload.ApiResponse;
import com.aggarjan.patrika.parichay.modules.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<ApiResponse<NotificationService.Feed>> feed(Principal principal) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.feed(principal.getName()),
                "Notifications fetched successfully"));
    }

    @PostMapping("/seen")
    public ResponseEntity<ApiResponse<Void>> markAllSeen(Principal principal) {
        notificationService.markAllSeen(principal.getName());
        return ResponseEntity.ok(ApiResponse.success(null, "Marked as read"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id, Principal principal) {
        notificationService.delete(id, principal.getName());
        return ResponseEntity.ok(ApiResponse.success(null, "Notification removed"));
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> clear(Principal principal) {
        notificationService.clear(principal.getName());
        return ResponseEntity.ok(ApiResponse.success(null, "Notifications cleared"));
    }
}
