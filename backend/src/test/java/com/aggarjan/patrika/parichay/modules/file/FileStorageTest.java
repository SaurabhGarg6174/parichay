package com.aggarjan.patrika.parichay.modules.file;

import com.aggarjan.patrika.parichay.core.exception.BadRequestException;
import com.aggarjan.patrika.parichay.modules.file.service.impl.FileStorageServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileStorageTest {

    @TempDir
    Path directory;

    private FileStorageServiceImpl storage() {
        var storage = new FileStorageServiceImpl();
        ReflectionTestUtils.setField(storage, "uploadDir", directory.toString());
        return storage;
    }

    @Test
    void namesImagesByContent() {
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
        String url = storage().store(new MockMultipartFile("file", "photo.html", "text/html", png));
        assertTrue(url.endsWith(".png"));
    }

    @Test
    void refusesAnythingElseEvenWithAnImageName() {
        var page = new MockMultipartFile("file", "photo.jpg", "image/jpeg",
                "<script>alert(1)</script>".getBytes());
        assertThrows(BadRequestException.class, () -> storage().store(page));
    }
}
