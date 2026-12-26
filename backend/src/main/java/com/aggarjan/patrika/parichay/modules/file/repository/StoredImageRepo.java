package com.aggarjan.patrika.parichay.modules.file.repository;

import com.aggarjan.patrika.parichay.modules.file.model.StoredImage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoredImageRepo extends JpaRepository<StoredImage, String> {
}
