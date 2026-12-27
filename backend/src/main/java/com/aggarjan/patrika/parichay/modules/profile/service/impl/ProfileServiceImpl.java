package com.aggarjan.patrika.parichay.modules.profile.service.impl;

import com.aggarjan.patrika.parichay.modules.profile.dto.BioDataSearchRequest;
import com.aggarjan.patrika.parichay.modules.profile.dto.BioDataSubmissionRequest;
import com.aggarjan.patrika.parichay.modules.profile.model.BioData;
import com.aggarjan.patrika.parichay.modules.profile.model.MembershipStatus;
import com.aggarjan.patrika.parichay.modules.profile.model.PhotoRequest;
import com.aggarjan.patrika.parichay.modules.profile.model.SuccessStory;
import com.aggarjan.patrika.parichay.modules.profile.repository.BioDataRepo;
import com.aggarjan.patrika.parichay.modules.profile.repository.BioDataSpecification;
import com.aggarjan.patrika.parichay.modules.profile.repository.MembershipStatusRepo;
import com.aggarjan.patrika.parichay.modules.profile.repository.PhotoRequestRepo;
import com.aggarjan.patrika.parichay.modules.profile.repository.ShortlistRepo;
import com.aggarjan.patrika.parichay.modules.profile.model.ShortlistEntry;
import com.aggarjan.patrika.parichay.modules.profile.repository.SuccessStoryRepo;
import com.aggarjan.patrika.parichay.modules.profile.service.ProfileService;
import com.aggarjan.patrika.parichay.modules.auth.service.UserService;
import com.aggarjan.patrika.parichay.core.exception.BadRequestException;
import com.aggarjan.patrika.parichay.core.exception.ResourceNotFoundException;
import com.aggarjan.patrika.parichay.modules.notification.service.NotificationService;
import com.aggarjan.patrika.parichay.modules.safety.service.BlockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Collections;
import java.util.List;

import com.aggarjan.patrika.parichay.modules.payment.model.MembershipPlan;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

        private final UserService userService;
        private final MembershipStatusRepo membershipStatusRepo;
        private final BioDataRepo bioDataRepo;
        private final PhotoRequestRepo photoRequestRepo;
        private final ShortlistRepo shortlistRepo;
        private final NotificationService notificationService;
        private final SuccessStoryRepo successStoryRepo;
        private final BlockService blockService;

        @Override
        @Transactional
        public BioData submitBioData(BioDataSubmissionRequest request, String userEmail) {
                log.info("Received bio-data submission for: {}", request.fullName());
                requireAdult(request.dob());

                var user = userService.getUserByEmailOrThrow(userEmail);

                // Sending the form again updates the one profile instead of failing or adding another.
                var existing = bioDataRepo.findByUser_Email(userEmail);
                if (existing.isPresent()) {
                        updateBioDataFields(existing.get(), request);
                        return bioDataRepo.save(existing.get());
                }

                MembershipStatus pendingStatus = membershipStatusRepo.findByName("PENDING")
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Initial status 'PENDING' not found in database"));

                BioData bioData = mapToBioData(request, user, pendingStatus);

                return bioDataRepo.save(bioData);
        }

        @Override
        public BioData getMyBioData(String email) {
                return bioDataRepo.findByUser_Email(email)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "BioData not found for user: " + email));
        }

        @Override
        @Transactional
        public BioData updateBioData(BioDataSubmissionRequest request, String email) {
                requireAdult(request.dob());
                BioData existingBioData = bioDataRepo.findByUser_Email(email)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "BioData not found. Please submit first."));

                // Update fields
                updateBioDataFields(existingBioData, request);

                return bioDataRepo.save(existingBioData);
        }

        @Override
        public BioData getBioDataById(Long id, String requesterEmail) {
                if (blockService.hiddenFrom(requesterEmail).contains(id)) {
                        throw new ResourceNotFoundException("BioData not found with id: " + id);
                }
                return bioDataRepo.findById(id)
                                .map(bioData -> {
                                        // For public view, only show ACTIVE profiles.
                                        if (!"ACTIVE".equals(bioData.getMembershipStatus().getName())) {
                                                throw new ResourceNotFoundException("BioData not found or not active.");
                                        }
                                        return maskBioDataIfNotActive(bioData, requesterEmail);
                                })
                                .orElseThrow(() -> new ResourceNotFoundException("BioData not found with id: " + id));
        }

        @Override
        public Page<BioData> getAllBioData(Pageable pageable, String requesterEmail) {
                return searchBioData(null, pageable, requesterEmail);
        }

        @Override
        @Transactional
        public void activateProfile(String userEmail, int days) {
                BioData bioData = bioDataRepo.findByUser_Email(userEmail)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "BioData not found for user: " + userEmail));

                MembershipStatus activeStatus = membershipStatusRepo.findByName("ACTIVE")
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Status 'ACTIVE' not found"));

                // Renewing early adds to the time already paid for.
                LocalDate expiry = bioData.getMembershipExpiresAt();
                LocalDate from = expiry != null && expiry.isAfter(today()) ? expiry : today();
                bioData.setMembershipExpiresAt(from.plusDays(days));
                bioData.setMembershipStatus(activeStatus);
                bioDataRepo.save(bioData);
                notificationService.notify(bioData.getUser(), "Your membership is active",
                                "Your membership is active until " + bioData.getMembershipExpiresAt().format(DATE) + ".",
                                "/dashboard/payment/memberships");
        }

        @Override
        @Transactional
        public void expireMemberships() {
                // Members activated before expiry existed get a year from today.
                bioDataRepo.findByMembershipStatus_NameAndMembershipExpiresAtIsNull("ACTIVE")
                                .forEach(b -> b.setMembershipExpiresAt(today().plusDays(MembershipPlan.YEARLY.days())));

                var expired = bioDataRepo
                                .findByMembershipStatus_NameAndMembershipExpiresAtLessThanEqual("ACTIVE", today());
                if (expired.isEmpty()) {
                        return;
                }
                MembershipStatus pending = membershipStatusRepo.findByName("PENDING")
                                .orElseThrow(() -> new ResourceNotFoundException("Status 'PENDING' not found"));
                expired.forEach(b -> {
                        b.setMembershipStatus(pending);
                        notificationService.notify(b.getUser(), "Your membership has expired",
                                        "Renew to appear in matches again.", "/dashboard/payment/memberships");
                });
                log.info("Expired {} memberships", expired.size());
        }

        private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH);

        private String nameOf(String email) {
                return bioDataRepo.findByUser_Email(email).map(BioData::getFullName).orElse("A member");
        }

        private static void requireAdult(LocalDate dob) {
                if (dob.isAfter(today().minusYears(18))) {
                        throw new BadRequestException("You must be at least 18 years old to create a profile");
                }
        }

        private static LocalDate today() {
                return LocalDate.now(ZoneId.of("Asia/Kolkata"));
        }

        @Override
        @Transactional
        public BioData updateProfileStatus(Long bioDataId, Long statusId) {
                BioData bioData = bioDataRepo.findById(bioDataId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "BioData not found with id: " + bioDataId));

                MembershipStatus status = membershipStatusRepo.findById(statusId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Status not found with id: " + statusId));

                // An admin activating someone with no paid time left grants a year.
                LocalDate expiry = bioData.getMembershipExpiresAt();
                if ("ACTIVE".equals(status.getName()) && (expiry == null || !expiry.isAfter(today()))) {
                        bioData.setMembershipExpiresAt(today().plusDays(MembershipPlan.YEARLY.days()));
                }
                boolean approved = "ACTIVE".equals(status.getName())
                                && (bioData.getMembershipStatus() == null
                                                || !"ACTIVE".equals(bioData.getMembershipStatus().getName()));
                bioData.setMembershipStatus(status);
                BioData saved = bioDataRepo.save(bioData);
                if (approved) {
                        notificationService.notify(saved.getUser(), "Your profile is approved",
                                        "Your profile is now visible to matches.", "/dashboard/matches");
                }
                return saved;
        }

        @Override
        public Page<BioData> getAllBioDataByStatusId(Long statusId, String search, Pageable pageable) {
                if (search != null && !search.trim().isEmpty()) {
                        return bioDataRepo.searchByStatus(statusId, search, pageable);
                }
                return bioDataRepo.findAllByMembershipStatus_Id(statusId, pageable);
        }

        @Override
        public Page<BioData> searchBioData(BioDataSearchRequest request, Pageable pageable, String requesterEmail) {
                var spec = BioDataSpecification.buildSearchSpec(request, requesterEmail,
                                blockService.hiddenFrom(requesterEmail));
                return bioDataRepo.findAll(spec, pageable)
                                .map(bioData -> maskBioDataIfNotActive(bioData, requesterEmail));
        }

        @Override
        public BioData getAdminBioDataById(Long id) {
                return bioDataRepo.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("BioData not found with id: " + id));
        }

        @Override
        public java.util.Map<String, Long> getProfileStats() {
                java.util.Map<String, Long> stats = new java.util.LinkedHashMap<>();
                stats.put("PENDING", bioDataRepo.countByMembershipStatus_Name("PENDING"));
                stats.put("ACTIVE", bioDataRepo.countByMembershipStatus_Name("ACTIVE"));
                stats.put("INACTIVE", bioDataRepo.countByMembershipStatus_Name("INACTIVE"));
                return stats;
        }

        @Override
        @Transactional
        public BioData updateVerificationStatus(Long bioDataId, boolean verified) {
                BioData bioData = bioDataRepo.findById(bioDataId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "BioData not found with id: " + bioDataId));
                bioData.setVerified(verified);
                return bioDataRepo.save(bioData);
        }

        @Override
        @Transactional
        public BioData updateCommunityVerificationStatus(Long bioDataId, boolean verified) {
                BioData bioData = bioDataRepo.findById(bioDataId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "BioData not found with id: " + bioDataId));
                bioData.setCommunityVerified(verified);
                return bioDataRepo.save(bioData);
        }

        @Override
        @Transactional
        public PhotoRequest requestPhotoAccess(Long profileId, String requesterEmail) {
                if (blockService.hiddenFrom(requesterEmail).contains(profileId)) {
                        throw new ResourceNotFoundException("Profile not found");
                }
                var existing = photoRequestRepo.findFirstByRequesterEmailAndTargetBioDataId(requesterEmail, profileId);
                if (existing.isPresent()) {
                        return existing.get();
                }
                PhotoRequest request = PhotoRequest.builder()
                                .requesterEmail(requesterEmail)
                                .targetBioDataId(profileId)
                                .status(PhotoRequest.RequestStatus.PENDING)
                                .build();
                PhotoRequest saved = photoRequestRepo.save(request);
                bioDataRepo.findById(profileId).ifPresent(target -> notificationService.notify(target.getUser(),
                                "New photo request",
                                nameOf(requesterEmail) + " would like to see your photo.", "/dashboard/profile"));
                return saved;
        }

        @Override
        @Transactional
        public PhotoRequest respondToPhotoRequest(Long requestId, String status, String ownerEmail) {
                // Someone else's request is reported as missing, so ids cannot be probed.
                PhotoRequest request = photoRequestRepo.findById(requestId)
                                .filter(r -> bioDataRepo.findByUser_Email(ownerEmail)
                                                .map(own -> own.getId().equals(r.getTargetBioDataId()))
                                                .orElse(false))
                                .orElseThrow(() -> new ResourceNotFoundException("Photo request not found"));
                var answer = PhotoRequest.RequestStatus.valueOf(status.toUpperCase());
                boolean newlyApproved = answer == PhotoRequest.RequestStatus.APPROVED && request.getStatus() != answer;
                request.setStatus(answer);
                PhotoRequest saved = photoRequestRepo.save(request);
                if (newlyApproved) {
                        notificationService.notify(userService.getUserByEmailOrThrow(request.getRequesterEmail()),
                                        "Photo request approved", nameOf(ownerEmail) + " has shown you their photo.",
                                        "/dashboard/matches/" + request.getTargetBioDataId());
                }
                return saved;
        }

        @Override
        public List<PhotoRequest> getIncomingPhotoRequests(String ownerEmail) {
                var bioDataOpt = bioDataRepo.findByUser_Email(ownerEmail);
                if (bioDataOpt.isEmpty()) return Collections.emptyList();
                var hidden = blockService.hiddenFrom(ownerEmail);
                return photoRequestRepo.findAllByTargetBioDataIdOrderByCreatedAtDesc(bioDataOpt.get().getId()).stream()
                                .filter(r -> bioDataRepo.findByUser_Email(r.getRequesterEmail())
                                                .map(requester -> !hidden.contains(requester.getId()))
                                                .orElse(true))
                                .toList();
        }


        private BioData mapToBioData(BioDataSubmissionRequest request,
                        com.aggarjan.patrika.parichay.modules.auth.model.User user, MembershipStatus status) {
                return BioData.builder()
                                .user(user)
                                .fullName(request.fullName())
                                .photoUrl(request.photoUrl())
                                .gender(request.gender())
                                .maritalStatus(request.maritalStatus())
                                .contactNumber(request.contactNumber())
                                .dob(request.dob())
                                .birthTime(request.birthTime())
                                .birthPlace(request.birthPlace())
                                .familyAddress(request.familyAddress())
                                .familyCity(request.familyCity())
                                .familyState(request.familyState())
                                .familyCountry(request.familyCountry())
                                .complexion(request.complexion())
                                .height(parseHeightToCm(request.height()))
                                .weight(request.weight())
                                .education(request.education())
                                .occupation(request.occupation())
                                .monthlyIncome(request.monthlyIncome())
                                .gotra(request.gotra())
                                .isManglik(request.isManglik())
                                .wearsSpectacles(request.wearsSpectacles())
                                .fatherName(request.fatherName())
                                .fatherOccupation(request.fatherOccupation())
                                .motherName(request.motherName())
                                .motherOccupation(request.motherOccupation())
                                .brothersMarried(request.brothersMarried())
                                .brothersUnmarried(request.brothersUnmarried())
                                .sistersMarried(request.sistersMarried())
                                .sistersUnmarried(request.sistersUnmarried())
                                .membershipStatus(status)
                                .isPhotoHidden(request.isPhotoHidden() != null ? request.isPhotoHidden() : false)
                                .build();
        }

        private BioData maskBioDataIfNotActive(BioData bioData, String requesterEmail) {
                boolean isActiveMember = false;
                String requesterGotra = null;
                if (requesterEmail != null) {
                        var requesterBioDataOpt = bioDataRepo.findByUser_Email(requesterEmail);
                        if (requesterBioDataOpt.isPresent()) {
                                BioData requesterBioData = requesterBioDataOpt.get();
                                if ("ACTIVE".equals(requesterBioData.getMembershipStatus().getName())) {
                                        isActiveMember = true;
                                }
                                requesterGotra = requesterBioData.getGotra();
                        }
                }

                // Set sameGotra flag
                if (requesterGotra != null && bioData.getGotra() != null
                                && requesterGotra.equalsIgnoreCase(bioData.getGotra())) {
                        bioData.setSameGotra(true);
                }

                // Photo masking logic
                if (bioData.isPhotoHidden()) {
                        boolean hasApprovedRequest = false;
                        if (requesterEmail != null) {
                                // Check if requester is the owner
                                if (requesterEmail.equals(bioData.getUser().getEmail())) {
                                        hasApprovedRequest = true;
                                } else {
                                        var request = photoRequestRepo.findFirstByRequesterEmailAndTargetBioDataId(requesterEmail,
                                                        bioData.getId());
                                        if (request.isPresent() && request.get().getStatus() == PhotoRequest.RequestStatus.APPROVED) {
                                                hasApprovedRequest = true;
                                        }
                                }
                        }
                        if (!hasApprovedRequest) {
                                bioData.setPhotoAccessible(false);
                        }
                }

                boolean isOwner = requesterEmail != null && requesterEmail.equals(bioData.getUser().getEmail());
                if (isActiveMember || isOwner) {
                        return bioData;
                }

                return BioData.builder()
                                .id(bioData.getId())
                                .fullName(bioData.getFullName())
                                .photoUrl(bioData.getPhotoUrl())
                                .gender(bioData.getGender())
                                .maritalStatus(bioData.getMaritalStatus())
                                .contactNumber("Unlock to view") // MASKED
                                .dob(bioData.getDob())
                                .birthTime(bioData.getBirthTime())
                                .birthPlace(bioData.getBirthPlace())
                                .familyAddress("Unlock to view") // MASKED
                                .familyCity(bioData.getFamilyCity())
                                .familyState(bioData.getFamilyState())
                                .familyCountry(bioData.getFamilyCountry())
                                .complexion(bioData.getComplexion())
                                .height(bioData.getHeight())
                                .weight(bioData.getWeight())
                                .education(bioData.getEducation())
                                .occupation(bioData.getOccupation())
                                .monthlyIncome(bioData.getMonthlyIncome())
                                .gotra(bioData.getGotra())
                                .isManglik(bioData.getIsManglik())
                                .wearsSpectacles(bioData.getWearsSpectacles())
                                .fatherName("Unlock to view") // MASKED
                                .fatherOccupation(bioData.getFatherOccupation())
                                .motherName("Unlock to view") // MASKED
                                .motherOccupation(bioData.getMotherOccupation())
                                .brothersMarried(bioData.getBrothersMarried())
                                .brothersUnmarried(bioData.getBrothersUnmarried())
                                .sistersMarried(bioData.getSistersMarried())
                                .sistersUnmarried(bioData.getSistersUnmarried())
                                .membershipStatus(bioData.getMembershipStatus())
                                .isVerified(bioData.isVerified())
                                .isCommunityVerified(bioData.isCommunityVerified())
                                .isPhotoHidden(bioData.isPhotoHidden())
                                .sameGotra(bioData.isSameGotra())
                                .isPhotoAccessible(bioData.isPhotoAccessible())
                                .user(bioData.getUser())
                                .build();
        }

        @Override
        @Transactional
        public void addToShortlist(Long bioDataId, String email) {
                if (shortlistRepo.findByUser_EmailAndBioData_Id(email, bioDataId).isPresent()) {
                        return;
                }
                var user = userService.getUserByEmailOrThrow(email);
                BioData target = bioDataRepo.findById(bioDataId)
                                .filter(b -> "ACTIVE".equals(b.getMembershipStatus().getName()))
                                .filter(b -> !blockService.hiddenFrom(email).contains(b.getId()))
                                .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
                if (email.equals(target.getUser().getEmail())) {
                        throw new BadRequestException("You cannot shortlist your own profile");
                }
                shortlistRepo.save(new ShortlistEntry(user, target));
        }

        @Override
        @Transactional
        public void removeFromShortlist(Long bioDataId, String email) {
                shortlistRepo.findByUser_EmailAndBioData_Id(email, bioDataId).ifPresent(shortlistRepo::delete);
        }

        @Override
        @Transactional(readOnly = true)
        public List<BioData> getShortlist(String email) {
                // Profiles no longer active stay saved but are not shown.
                var hidden = blockService.hiddenFrom(email);
                return shortlistRepo.findAllByUser_EmailOrderByIdDesc(email).stream()
                                .map(ShortlistEntry::getBioData)
                                .filter(b -> "ACTIVE".equals(b.getMembershipStatus().getName()))
                                .filter(b -> !hidden.contains(b.getId()))
                                .map(b -> maskBioDataIfNotActive(b, email))
                                .toList();
        }

        @Override
        public BioData viewAs(BioData bioData, String requesterEmail) {
                return maskBioDataIfNotActive(bioData, requesterEmail);
        }

        @Override
        public List<SuccessStory> getAllSuccessStories() {
                return successStoryRepo.findAll();
        }

        private void updateBioDataFields(BioData bioData, BioDataSubmissionRequest request) {
                bioData.setFullName(request.fullName());
                bioData.setPhotoUrl(request.photoUrl());
                bioData.setGender(request.gender());
                bioData.setMaritalStatus(request.maritalStatus());
                bioData.setContactNumber(request.contactNumber());
                bioData.setDob(request.dob());
                bioData.setBirthTime(request.birthTime());
                bioData.setBirthPlace(request.birthPlace());
                bioData.setFamilyAddress(request.familyAddress());
                bioData.setFamilyCity(request.familyCity());
                bioData.setFamilyState(request.familyState());
                bioData.setFamilyCountry(request.familyCountry());
                bioData.setComplexion(request.complexion());
                bioData.setHeight(parseHeightToCm(request.height()));
                bioData.setWeight(request.weight());
                bioData.setEducation(request.education());
                bioData.setOccupation(request.occupation());
                bioData.setMonthlyIncome(request.monthlyIncome());
                bioData.setGotra(request.gotra());
                bioData.setIsManglik(request.isManglik());
                bioData.setWearsSpectacles(request.wearsSpectacles());
                bioData.setFatherName(request.fatherName());
                bioData.setFatherOccupation(request.fatherOccupation());
                bioData.setMotherName(request.motherName());
                bioData.setMotherOccupation(request.motherOccupation());
                bioData.setBrothersMarried(request.brothersMarried());
                bioData.setBrothersUnmarried(request.brothersUnmarried());
                bioData.setSistersMarried(request.sistersMarried());
                bioData.setSistersUnmarried(request.sistersUnmarried());
                bioData.setPhotoHidden(request.isPhotoHidden() != null ? request.isPhotoHidden() : false);
        }

    private Integer parseHeightToCm(String heightStr) {
        if (heightStr == null || heightStr.trim().isEmpty()) {
            return null;
        }
        try {
            String lower = heightStr.toLowerCase();
            // Check for ft/in format (e.g., "5ft 10in")
            if (lower.contains("ft")) {
                var cleaned = lower.replace("ft", " ").replace("in", " ").trim();
                var parts = cleaned.split("\\s+");
                if (parts.length >= 2) {
                    int ft = Integer.parseInt(parts[0]);
                    int in = Integer.parseInt(parts[1]);
                    return (int) Math.round((ft * 30.48) + (in * 2.54));
                } else if (parts.length == 1) {
                    int ft = Integer.parseInt(parts[0]);
                    return (int) Math.round(ft * 30.48);
                }
            }
            // Check for "cm" suffix or just plain number
            var cmStr = lower.replace("cm", "").trim();
            return (int) Math.round(Double.parseDouble(cmStr));
        } catch (Exception e) {
            log.warn("Failed to parse height: {}", heightStr);
            return null;
        }
    }
}