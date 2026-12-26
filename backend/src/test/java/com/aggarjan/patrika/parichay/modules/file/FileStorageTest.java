package com.aggarjan.patrika.parichay.modules.file;

import com.aggarjan.patrika.parichay.core.exception.BadRequestException;
import com.aggarjan.patrika.parichay.modules.file.model.StoredImage;
import com.aggarjan.patrika.parichay.modules.file.repository.StoredImageRepo;
import com.aggarjan.patrika.parichay.modules.file.service.impl.FileStorageServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class FileStorageTest {

    private final StoredImageRepo images = mock(StoredImageRepo.class);

    private FileStorageServiceImpl storage() {
        return new FileStorageServiceImpl(images);
    }

    @Test
    void namesImagesByContent() {
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
        String url = storage().store(new MockMultipartFile("file", "photo.html", "text/html", png));
        assertTrue(url.endsWith(".png"));

        var saved = ArgumentCaptor.forClass(StoredImage.class);
        verify(images).save(saved.capture());
        assertEquals("/uploads/" + saved.getValue().getName(), url);
        assertEquals("image/png", saved.getValue().getContentType());
        assertArrayEquals(png, saved.getValue().getData());
    }

    @Test
    void refusesAnythingElseEvenWithAnImageName() {
        var page = new MockMultipartFile("file", "photo.jpg", "image/jpeg",
                "<script>alert(1)</script>".getBytes());
        assertThrows(BadRequestException.class, () -> storage().store(page));
    }
}
