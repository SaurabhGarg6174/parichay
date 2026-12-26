package com.aggarjan.patrika.parichay.modules.file.controller;

import com.aggarjan.patrika.parichay.modules.file.repository.StoredImageRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.TimeUnit;

@RestController
@RequiredArgsConstructor
public class ImageController {

    private final StoredImageRepo images;

    @GetMapping("/uploads/{name:.+}")
    public ResponseEntity<byte[]> image(@PathVariable String name) {
        return images.findById(name)
                .map(image -> ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(image.getContentType()))
                        // A name is never reused, so browsers can keep the picture.
                        .cacheControl(CacheControl.maxAge(30, TimeUnit.DAYS))
                        .body(image.getData()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
