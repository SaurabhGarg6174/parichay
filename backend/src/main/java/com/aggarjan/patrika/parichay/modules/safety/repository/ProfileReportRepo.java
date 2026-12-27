package com.aggarjan.patrika.parichay.modules.safety.repository;

import com.aggarjan.patrika.parichay.modules.safety.model.ProfileReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProfileReportRepo extends JpaRepository<ProfileReport, Long> {

    Optional<ProfileReport> findByReporter_EmailAndBioData_Id(String email, Long bioDataId);

    List<ProfileReport> findAllByStatusOrderByUpdatedAtDesc(ProfileReport.Status status);
}
