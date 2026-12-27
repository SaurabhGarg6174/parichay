package com.aggarjan.patrika.parichay.modules.safety.model;

import com.aggarjan.patrika.parichay.core.model.BaseEntity;
import com.aggarjan.patrika.parichay.modules.auth.model.User;
import com.aggarjan.patrika.parichay.modules.profile.model.BioData;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** A member's complaint about a profile. One per member and profile; reporting again reopens it. */
@Entity
@Table(name = "tbl_reports", uniqueConstraints = @UniqueConstraint(columnNames = { "reporter_id", "bio_data_id" }))
@Getter
@Setter
@NoArgsConstructor
public class ProfileReport extends BaseEntity {

    public enum Reason {
        FAKE_PROFILE, WRONG_INFORMATION, INAPPROPRIATE_PHOTO, HARASSMENT, ASKING_FOR_MONEY, DOWRY_DEMAND,
        ALREADY_MARRIED, OTHER
    }

    public enum Status {
        OPEN, RESOLVED, DISMISSED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "reporter_id")
    private User reporter;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "bio_data_id")
    private BioData bioData;

    // Plain strings in the database, so new reasons do not trip an old check constraint.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(40)")
    private Reason reason;

    @Column(length = 1000)
    private String details;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(20)")
    private Status status = Status.OPEN;

    public ProfileReport(User reporter, BioData bioData) {
        this.reporter = reporter;
        this.bioData = bioData;
    }
}
