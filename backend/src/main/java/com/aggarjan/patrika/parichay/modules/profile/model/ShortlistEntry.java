package com.aggarjan.patrika.parichay.modules.profile.model;

import com.aggarjan.patrika.parichay.core.model.BaseEntity;
import com.aggarjan.patrika.parichay.modules.auth.model.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** A profile a member saved to look at again. */
@Entity
@Table(name = "tbl_shortlist", uniqueConstraints = @UniqueConstraint(columnNames = { "user_id", "bio_data_id" }))
@Getter
@NoArgsConstructor
public class ShortlistEntry extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The database removes the entry when either side is deleted.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "bio_data_id")
    private BioData bioData;

    public ShortlistEntry(User user, BioData bioData) {
        this.user = user;
        this.bioData = bioData;
    }
}
