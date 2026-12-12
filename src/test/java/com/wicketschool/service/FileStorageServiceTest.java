package com.wicketschool.service;

import com.wicketschool.SchoolSpringTest;
import com.wicketschool.domain.UploadedFile;
import com.wicketschool.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SchoolSpringTest
@Transactional
class FileStorageServiceTest {

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private UserService userService;

    private User alice;
    private User bob;

    @BeforeEach
    void createUsers() {
        alice = userService.register("alice", "Alice", "alice@example.com", "secret-123");
        bob = userService.register("bob", "Bob", "bob@example.com", "secret-123");
    }

    @Test
    void storesBytesOnDiskAndMetadataInTheDatabase() throws IOException {
        UploadedFile file = fileStorageService.store(alice.getId(), "notes.txt", "text/plain", text("Hello, Wicket!"), " my notes ");

        Path path = fileStorageService.pathOf(file);
        assertThat(path).exists();
        assertThat(Files.readString(path)).isEqualTo("Hello, Wicket!");
        assertThat(path.getFileName().toString()).isEqualTo(file.getStoredName()).isNotEqualTo("notes.txt");
        assertThat(file.getOriginalName()).isEqualTo("notes.txt");
        assertThat(file.getSizeBytes()).isEqualTo(14);
        assertThat(file.getContentType()).isEqualTo("text/plain");
        assertThat(file.getDescription()).isEqualTo("my notes");
    }

    @Test
    void membersOnlySeeTheirOwnFiles() {
        UploadedFile alicesFile = fileStorageService.store(alice.getId(), "a.txt", "text/plain", text("a"), null);
        fileStorageService.store(bob.getId(), "b.txt", "text/plain", text("b"), null);

        assertThat(fileStorageService.findByOwner(alice.getId())).extracting(UploadedFile::getOriginalName).containsExactly("a.txt");
        assertThat(fileStorageService.findForOwner(alicesFile.getId(), alice.getId())).isPresent();
        assertThat(fileStorageService.findForOwner(alicesFile.getId(), bob.getId())).isEmpty();
    }

    @Test
    void onlyTheOwnerCanDeleteAFile() {
        UploadedFile file = fileStorageService.store(alice.getId(), "a.txt", "text/plain", text("a"), null);
        Path path = fileStorageService.pathOf(file);

        assertThat(fileStorageService.delete(file.getId(), bob.getId())).isFalse();
        assertThat(path).exists();

        assertThat(fileStorageService.delete(file.getId(), alice.getId())).isTrue();
        assertThat(path).doesNotExist();
        assertThat(fileStorageService.findByOwner(alice.getId())).isEmpty();
    }

    @Test
    void rejectsFilesAboveTheSizeLimitAndLeavesNothingBehind() {
        long before = fileStorageService.count();
        byte[] tooLarge = new byte[(int) fileStorageService.getMaxSizeBytes() + 1];

        assertThatThrownBy(() -> fileStorageService.store(alice.getId(), "big.bin", "application/octet-stream",
                new ByteArrayInputStream(tooLarge), null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(fileStorageService.count()).isEqualTo(before);
    }

    @Test
    void countsFilesAndBytes() {
        long files = fileStorageService.count();
        long bytes = fileStorageService.totalBytes();

        fileStorageService.store(alice.getId(), "a.txt", "text/plain", text("12345"), null);

        assertThat(fileStorageService.count()).isEqualTo(files + 1);
        assertThat(fileStorageService.totalBytes()).isEqualTo(bytes + 5);
    }

    @Test
    void sanitizesFileNamesSentByBrowsers() {
        assertThat(FileStorageService.sanitizeFileName("C:\\Users\\me\\report.pdf")).isEqualTo("report.pdf");
        assertThat(FileStorageService.sanitizeFileName("../../etc/passwd")).isEqualTo("passwd");
        assertThat(FileStorageService.sanitizeFileName("bad\u0000name\n.txt")).isEqualTo("badname.txt");
        assertThat(FileStorageService.sanitizeFileName("   ")).isEqualTo("unnamed");
        assertThat(FileStorageService.sanitizeFileName(null)).isEqualTo("unnamed");
        assertThat(FileStorageService.sanitizeFileName("x".repeat(300) + ".txt")).hasSize(255).endsWith(".txt");
    }

    private static InputStream text(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }
}
