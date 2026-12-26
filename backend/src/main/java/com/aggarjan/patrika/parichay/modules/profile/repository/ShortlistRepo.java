package com.aggarjan.patrika.parichay.modules.profile.repository;

import com.aggarjan.patrika.parichay.modules.profile.model.ShortlistEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShortlistRepo extends JpaRepository<ShortlistEntry, Long> {

    List<ShortlistEntry> findAllByUser_EmailOrderByIdDesc(String email);

    Optional<ShortlistEntry> findByUser_EmailAndBioData_Id(String email, Long bioDataId);
}
