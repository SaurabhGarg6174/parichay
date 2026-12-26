package com.aggarjan.patrika.parichay.modules.profile.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.aggarjan.patrika.parichay.modules.profile.dto.BioDataSearchRequest;
import com.aggarjan.patrika.parichay.modules.profile.dto.BioDataSubmissionRequest;
import com.aggarjan.patrika.parichay.modules.profile.model.BioData;
import com.aggarjan.patrika.parichay.modules.profile.model.PhotoRequest;
import com.aggarjan.patrika.parichay.modules.profile.model.SuccessStory;
import jakarta.validation.Valid;

import java.util.Map;
import java.util.List;

public interface ProfileService {
    BioData submitBioData(@Valid BioDataSubmissionRequest request, String userEmail);

    BioData getMyBioData(String email);

    BioData updateBioData(@Valid BioDataSubmissionRequest request, String email);

    BioData getBioDataById(Long id, String requesterEmail);

    Page<BioData> getAllBioData(Pageable pageable, String requesterEmail);

    Page<BioData> searchBioData(BioDataSearchRequest request, Pageable pageable, String requesterEmail);

    void activateProfile(String userEmail, int days);

    /** Moves members whose paid period is over back to payment pending. */
    void expireMemberships();

    BioData updateProfileStatus(Long bioDataId, Long statusId);

    Page<BioData> getAllBioDataByStatusId(Long statusId, String search, Pageable pageable);

    BioData getAdminBioDataById(Long id);

    Map<String, Long> getProfileStats();
    BioData updateVerificationStatus(Long bioDataId, boolean verified);
    BioData updateCommunityVerificationStatus(Long bioDataId, boolean verified);

    PhotoRequest requestPhotoAccess(Long profileId, String requesterEmail);
    PhotoRequest respondToPhotoRequest(Long requestId, String status, String ownerEmail);
    List<PhotoRequest> getIncomingPhotoRequests(String ownerEmail);

    List<SuccessStory> getAllSuccessStories();

    void addToShortlist(Long bioDataId, String email);

    void removeFromShortlist(Long bioDataId, String email);

    java.util.List<com.aggarjan.patrika.parichay.modules.profile.model.BioData> getShortlist(String email);

    /** The profile with everything this viewer may not see removed. */
    com.aggarjan.patrika.parichay.modules.profile.model.BioData viewAs(
            com.aggarjan.patrika.parichay.modules.profile.model.BioData bioData, String requesterEmail);
}
