package com.aggarjan.patrika.parichay.modules.safety.service;

import com.aggarjan.patrika.parichay.core.exception.BadRequestException;
import com.aggarjan.patrika.parichay.core.exception.ResourceNotFoundException;
import com.aggarjan.patrika.parichay.modules.auth.service.UserService;
import com.aggarjan.patrika.parichay.modules.profile.model.BioData;
import com.aggarjan.patrika.parichay.modules.profile.repository.BioDataRepo;
import com.aggarjan.patrika.parichay.modules.safety.model.ProfileBlock;
import com.aggarjan.patrika.parichay.modules.safety.repository.ProfileBlockRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class BlockService {

    public record Item(Long profileId, String fullName, String familyCity) {
    }

    private final ProfileBlockRepo blocks;
    private final BioDataRepo bioDataRepo;
    private final UserService userService;

    /** Profiles this member must not see: ones they blocked, and ones whose owner blocked them. */
    @Transactional(readOnly = true)
    public Set<Long> hiddenFrom(String email) {
        if (email == null) {
            return Set.of();
        }
        Set<Long> ids = new HashSet<>(blocks.blockedBy(email));
        ids.addAll(blocks.blockersOf(email));
        return ids;
    }

    @Transactional
    public void block(Long bioDataId, String email) {
        if (blocks.findByBlocker_EmailAndBlocked_Id(email, bioDataId).isPresent()) {
            return;
        }
        BioData target = bioDataRepo.findById(bioDataId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
        if (email.equals(target.getUser().getEmail())) {
            throw new BadRequestException("You cannot block your own profile");
        }
        blocks.save(new ProfileBlock(userService.getUserByEmailOrThrow(email), target));
    }

    @Transactional
    public void unblock(Long bioDataId, String email) {
        blocks.findByBlocker_EmailAndBlocked_Id(email, bioDataId).ifPresent(blocks::delete);
    }

    @Transactional(readOnly = true)
    public List<Item> list(String email) {
        return blocks.findAllByBlocker_EmailOrderByIdDesc(email).stream()
                .map(b -> new Item(b.getBlocked().getId(), b.getBlocked().getFullName(),
                        b.getBlocked().getFamilyCity()))
                .toList();
    }
}
