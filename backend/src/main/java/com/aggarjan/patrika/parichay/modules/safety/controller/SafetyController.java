package com.aggarjan.patrika.parichay.modules.safety.controller;

import com.aggarjan.patrika.parichay.core.payload.ApiResponse;
import com.aggarjan.patrika.parichay.modules.safety.model.ProfileReport;
import com.aggarjan.patrika.parichay.modules.safety.service.BlockService;
import com.aggarjan.patrika.parichay.modules.safety.service.ReportService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class SafetyController {

    public record NewReport(@NotNull ProfileReport.Reason reason, @Size(max = 1000) String details, boolean block) {
    }

    public record Decision(@NotNull ReportService.Action action) {
    }

    private final BlockService blockService;
    private final ReportService reportService;

    @GetMapping("/profiles/blocks")
    public ResponseEntity<ApiResponse<List<BlockService.Item>>> blocks(Principal principal) {
        return ResponseEntity.ok(ApiResponse.success(blockService.list(principal.getName()), "Blocked profiles"));
    }

    @PutMapping("/profiles/{id}/block")
    public ResponseEntity<ApiResponse<Void>> block(@PathVariable Long id, Principal principal) {
        blockService.block(id, principal.getName());
        return ResponseEntity.ok(ApiResponse.success(null, "Profile blocked"));
    }

    @DeleteMapping("/profiles/{id}/block")
    public ResponseEntity<ApiResponse<Void>> unblock(@PathVariable Long id, Principal principal) {
        blockService.unblock(id, principal.getName());
        return ResponseEntity.ok(ApiResponse.success(null, "Profile unblocked"));
    }

    @PostMapping("/profiles/{id}/report")
    public ResponseEntity<ApiResponse<Void>> report(@PathVariable Long id, @Valid @RequestBody NewReport body,
            Principal principal) {
        reportService.report(id, body.reason(), body.details(), body.block(), principal.getName());
        return ResponseEntity.ok(ApiResponse.success(null, "Report sent"));
    }

    // /admin/** is limited to admins by the security configuration.
    @GetMapping("/admin/reports")
    public ResponseEntity<ApiResponse<List<ReportService.Item>>> reports(
            @RequestParam(defaultValue = "OPEN") ProfileReport.Status status) {
        return ResponseEntity.ok(ApiResponse.success(reportService.list(status), "Reports"));
    }

    @PatchMapping("/admin/reports/{id}")
    public ResponseEntity<ApiResponse<Void>> handle(@PathVariable Long id, @Valid @RequestBody Decision decision) {
        reportService.handle(id, decision.action());
        return ResponseEntity.ok(ApiResponse.success(null, "Report updated"));
    }
}
