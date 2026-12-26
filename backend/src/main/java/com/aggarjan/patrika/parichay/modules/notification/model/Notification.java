package com.aggarjan.patrika.parichay.modules.notification.model;

import com.aggarjan.patrika.parichay.core.model.BaseEntity;
import com.aggarjan.patrika.parichay.modules.auth.model.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "tbl_notifications", indexes = @Index(columnList = "user_id"))
@Getter
@NoArgsConstructor
public class Notification extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 500)
    private String message;

    /** Page of the app that the notification is about. */
    private String link;

    @Setter
    private boolean seen;

    public Notification(User user, String title, String message, String link) {
        this.user = user;
        this.title = title;
        this.message = message;
        this.link = link;
    }
}
