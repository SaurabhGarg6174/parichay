package com.aggarjan.patrika.parichay.modules.profile.model;

import com.aggarjan.patrika.parichay.core.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** One member telling another they are interested. The other side accepts or declines. */
@Entity
@Table(name = "tbl_interests", uniqueConstraints = @UniqueConstraint(columnNames = { "sender_id", "receiver_id" }))
@Getter
@Setter
@NoArgsConstructor
public class Interest extends BaseEntity {

    public enum Status {
        PENDING, ACCEPTED, DECLINED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "sender_id")
    private BioData sender;

    @ManyToOne(optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "receiver_id")
    private BioData receiver;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDING;

    public Interest(BioData sender, BioData receiver) {
        this.sender = sender;
        this.receiver = receiver;
    }
}
