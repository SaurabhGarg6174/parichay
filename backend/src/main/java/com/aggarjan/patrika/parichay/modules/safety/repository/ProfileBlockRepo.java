package com.aggarjan.patrika.parichay.modules.safety.repository;

import com.aggarjan.patrika.parichay.modules.safety.model.ProfileBlock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProfileBlockRepo extends JpaRepository<ProfileBlock, Long> {

    Optional<ProfileBlock> findByBlocker_EmailAndBlocked_Id(String email, Long bioDataId);

    List<ProfileBlock> findAllByBlocker_EmailOrderByIdDesc(String email);

    @Query("select b.blocked.id from ProfileBlock b where b.blocker.email = :email")
    List<Long> blockedBy(String email);

    /** Profiles whose owners have blocked this member. */
    @Query("select own.id from ProfileBlock b, BioData own where own.user = b.blocker and b.blocked.user.email = :email")
    List<Long> blockersOf(String email);
}
