package com.aggarjan.patrika.parichay.modules.file.model;

import jakarta.persistence.*;
import lombok.*;

/** An uploaded picture. Kept in the database because free hosts wipe the server's disk. */
@Entity
@Table(name = "stored_images")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class StoredImage {

    public static final int MAX_BYTES = 2 * 1024 * 1024;

    /** The random file name that appears in the URL. */
    @Id
    private String name;

    @Column(nullable = false)
    private String contentType;

    // Named outright: left to itself Hibernate picks a large object here, not bytea.
    @Column(nullable = false, columnDefinition = "bytea")
    private byte[] data;
}
