package com.aggarjan.patrika.parichay.modules.profile.service;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@Lazy(false)
@RequiredArgsConstructor
public class MembershipExpiryJob {

    private final ProfileService profileService;

    // Hourly rather than at midnight, so a server that was asleep or restarted still catches up.
    @Scheduled(initialDelay = 1, fixedDelay = 60, timeUnit = TimeUnit.MINUTES)
    public void run() {
        profileService.expireMemberships();
    }
}
