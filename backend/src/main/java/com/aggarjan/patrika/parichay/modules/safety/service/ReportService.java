package com.aggarjan.patrika.parichay.modules.safety.service;

import com.aggarjan.patrika.parichay.core.exception.BadRequestException;
import com.aggarjan.patrika.parichay.core.exception.ResourceNotFoundException;
import com.aggarjan.patrika.parichay.modules.auth.repository.UserRepository;
import com.aggarjan.patrika.parichay.modules.auth.service.UserService;
import com.aggarjan.patrika.parichay.modules.notification.service.NotificationService;
import com.aggarjan.patrika.parichay.modules.profile.model.BioData;
import com.aggarjan.patrika.parichay.modules.profile.repository.BioDataRepo;
import com.aggarjan.patrika.parichay.modules.profile.repository.MembershipStatusRepo;
import com.aggarjan.patrika.parichay.modules.profile.service.ProfileService;
import com.aggarjan.patrika.parichay.modules.safety.model.ProfileReport;
import com.aggarjan.patrika.parichay.modules.safety.repository.ProfileReportRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    public enum Action {
        RESOLVE, DISMISS, DEACTIVATE
    }

    public record Item(Long id, ProfileReport.Reason reason, String details, ProfileReport.Status status,
            Long profileId, String profileName, String profileStatus, String reportedBy, LocalDateTime createdAt) {
    }

    private final ProfileReportRepo reports;
    private final BlockService blockService;
    private final BioDataRepo bioDataRepo;
    private final MembershipStatusRepo statuses;
    private final ProfileService profileService;
    private final UserService userService;
    private final UserRepository users;
    private final NotificationService notificationService;

    @Transactional
    public void report(Long bioDataId, ProfileReport.Reason reason, String details, boolean block, String email) {
        String text = details == null ? "" : details.trim();
        if (reason == ProfileReport.Reason.OTHER && text.isEmpty()) {
            throw new BadRequestException("Please describe the problem");
        }
        BioData target = bioDataRepo.findById(bioDataId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
        if (email.equals(target.getUser().getEmail())) {
            throw new BadRequestException("You cannot report your own profile");
        }

        var existing = reports.findByReporter_EmailAndBioData_Id(email, bioDataId);
        boolean alreadyOpen = existing.map(r -> r.getStatus() == ProfileReport.Status.OPEN).orElse(false);
        ProfileReport report = existing
                .orElseGet(() -> new ProfileReport(userService.getUserByEmailOrThrow(email), target));
        report.setReason(reason);
        report.setDetails(text.isEmpty() ? null : text);
        report.setStatus(ProfileReport.Status.OPEN);
        reports.save(report);

        if (block) {
            blockService.block(bioDataId, email);
        }
        // Once per open report, so repeats do not flood the admins.
        if (!alreadyOpen) {
            users.findByRoles_Name("ADMIN").forEach(admin -> notificationService.notify(admin,
                    "A profile was reported", target.getFullName() + " was reported by a member.",
                    "/dashboard/admin/reports"));
        }
    }

    @Transactional(readOnly = true)
    public List<Item> list(ProfileReport.Status status) {
        return reports.findAllByStatusOrderByUpdatedAtDesc(status).stream()
                .map(r -> new Item(r.getId(), r.getReason(), r.getDetails(), r.getStatus(), r.getBioData().getId(),
                        r.getBioData().getFullName(), r.getBioData().getMembershipStatus().getName(),
                        r.getReporter().getEmail(), r.getCreatedAt()))
                .toList();
    }

    @Transactional
    public void handle(Long reportId, Action action) {
        ProfileReport report = reports.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found"));
        if (action == Action.DEACTIVATE) {
            var inactive = statuses.findByName("INACTIVE")
                    .orElseThrow(() -> new ResourceNotFoundException("Status 'INACTIVE' not found"));
            profileService.updateProfileStatus(report.getBioData().getId(), inactive.getId());
        }
        report.setStatus(action == Action.DISMISS ? ProfileReport.Status.DISMISSED : ProfileReport.Status.RESOLVED);
        reports.save(report);
    }
}
