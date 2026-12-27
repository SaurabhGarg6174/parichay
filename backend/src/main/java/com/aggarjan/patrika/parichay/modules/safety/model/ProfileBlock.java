package com.aggarjan.patrika.parichay.modules.safety.model;

import com.aggarjan.patrika.parichay.core.model.BaseEntity;
import com.aggarjan.patrika.parichay.modules.auth.model.User;
import com.aggarjan.patrika.parichay.modules.profile.model.BioData;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** A member who no longer wants to see a profile, or be seen by its owner. */
@Entity
@Table(name = "tbl_blocks", uniqueConstraints = @UniqueConstraint(columnNames = { "blocker_id", "bio_data_id" }))
@Getter
@NoArgsConstructor
public class ProfileBlock extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "blocker_id")
    private User blocker;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "bio_data_id")
    private BioData blocked;

    public ProfileBlock(User blocker, BioData blocked) {
        this.blocker = blocker;
        this.blocked = blocked;
    }
}
