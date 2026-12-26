package com.aggarjan.patrika.parichay.modules.profile.controller;

import com.aggarjan.patrika.parichay.core.payload.ApiResponse;
import com.aggarjan.patrika.parichay.modules.profile.model.Interest;
import com.aggarjan.patrika.parichay.modules.profile.service.InterestService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/v1/profiles")
@RequiredArgsConstructor
public class InterestController {

    public record Answer(@NotNull Interest.Status status) {
    }

    private final InterestService interestService;

    @GetMapping("/interests")
    public ResponseEntity<ApiResponse<InterestService.Inbox>> inbox(Principal principal) {
        return ResponseEntity.ok(ApiResponse.success(interestService.inbox(principal.getName()),
                "Interests fetched successfully"));
    }

    @PostMapping("/{id}/interest")
    public ResponseEntity<ApiResponse<Void>> send(@PathVariable Long id, Principal principal) {
        interestService.send(id, principal.getName());
        return ResponseEntity.ok(ApiResponse.success(null, "Interest sent"));
    }

    @PatchMapping("/interests/{interestId}")
    public ResponseEntity<ApiResponse<Void>> respond(@PathVariable Long interestId,
            @Valid @RequestBody Answer answer, Principal principal) {
        interestService.respond(interestId, answer.status(), principal.getName());
        return ResponseEntity.ok(ApiResponse.success(null, "Response saved"));
    }
}
