package com.aggarjan.patrika.parichay.modules.notification.repository;

import com.aggarjan.patrika.parichay.modules.notification.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface NotificationRepo extends JpaRepository<Notification, Long> {

    List<Notification> findTop30ByUser_EmailOrderByIdDesc(String email);

    long countByUser_EmailAndSeenFalse(String email);

    @Modifying
    @Query("update Notification n set n.seen = true where n.seen = false and n.user in (select u from User u where u.email = :email)")
    void markAllSeen(String email);

    // Both are limited to the member's own rows.
    @Modifying
    @Query("delete from Notification n where n.id = :id and n.user in (select u from User u where u.email = :email)")
    void deleteOne(Long id, String email);

    @Modifying
    @Query("delete from Notification n where n.user in (select u from User u where u.email = :email)")
    void deleteAllFor(String email);
}
