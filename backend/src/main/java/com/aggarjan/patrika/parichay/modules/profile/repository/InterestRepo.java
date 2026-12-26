package com.aggarjan.patrika.parichay.modules.profile.repository;

import com.aggarjan.patrika.parichay.modules.profile.model.Interest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InterestRepo extends JpaRepository<Interest, Long> {

    Optional<Interest> findBySender_IdAndReceiver_Id(Long senderId, Long receiverId);

    List<Interest> findAllBySender_IdOrderByIdDesc(Long senderId);

    List<Interest> findAllByReceiver_IdOrderByIdDesc(Long receiverId);
}
