package com.aggarjan.patrika.parichay.modules.file.service.impl;

import com.aggarjan.patrika.parichay.core.exception.BadRequestException;
import com.aggarjan.patrika.parichay.modules.file.service.FileStorageService;
import com.aggarjan.patrika.parichay.modules.file.model.StoredImage;
import com.aggarjan.patrika.parichay.modules.file.repository.StoredImageRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileStorageServiceImpl implements FileStorageService {

    private final StoredImageRepo images;

    @Override
    public String store(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }
        // The app resizes photos well below this; the limit protects the database.
        if (file.getSize() > StoredImage.MAX_BYTES) {
            throw new BadRequestException("Image must be smaller than 2 MB");
        }

        // Decided from the content: the name and content type are whatever the client says.
        String extension = imageExtension(file);
        String name = UUID.randomUUID() + extension;
        String contentType = "image/" + (extension.equals(".jpg") ? "jpeg" : extension.substring(1));

        try {
            images.save(new StoredImage(name, contentType, file.getBytes()));
        } catch (IOException e) {
            log.error("Failed to read upload", e);
            throw new BadRequestException("Could not read the file");
        }
        return "/uploads/" + name;
    }

    private static String imageExtension(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            byte[] head = in.readNBytes(12);
            if (startsWith(head, 0, 0xFF, 0xD8, 0xFF)) {
                return ".jpg";
            }
            if (startsWith(head, 0, 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A)) {
                return ".png";
            }
            if (startsWith(head, 0, 'R', 'I', 'F', 'F') && startsWith(head, 8, 'W', 'E', 'B', 'P')) {
                return ".webp";
            }
        } catch (IOException e) {
            throw new BadRequestException("Could not read the file");
        }
        throw new BadRequestException("Only JPG, PNG or WebP images can be uploaded");
    }

    private static boolean startsWith(byte[] data, int offset, int... signature) {
        if (data.length < offset + signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if (data[offset + i] != (byte) signature[i]) {
                return false;
            }
        }
        return true;
    }
}
