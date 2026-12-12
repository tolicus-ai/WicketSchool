package com.wicketschool.service;

import com.wicketschool.domain.UploadedFile;
import com.wicketschool.domain.User;
import com.wicketschool.repository.UploadedFileRepository;
import com.wicketschool.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

/**
 * Stores uploaded files: bytes on disk, metadata in the database.
 * <p>
 * Security rules implemented here:
 * <ul>
 *     <li>files are saved under a random name, never under the name sent by the browser;</li>
 *     <li>every read or delete is scoped to the owner, so one member can never reach another
 *     member's files;</li>
 *     <li>the size limit is checked again here, not only in the form.</li>
 * </ul>
 */
@Service
@Transactional
public class FileStorageService {

    private static final Logger LOG = LoggerFactory.getLogger(FileStorageService.class);
    private static final int MAX_NAME_LENGTH = 255;

    private final UploadedFileRepository files;
    private final UserRepository users;
    private final Path uploadDirectory;
    private final long maxSizeBytes;

    public FileStorageService(UploadedFileRepository files,
                              UserRepository users,
                              @Value("${school.upload.dir}") String uploadDirectory,
                              @Value("${school.upload.max-size-kb:5120}") long maxSizeKb) {
        this.files = files;
        this.users = users;
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
        this.maxSizeBytes = maxSizeKb * 1024;
        createDirectory(this.uploadDirectory);
    }

    public long getMaxSizeBytes() {
        return maxSizeBytes;
    }

    public UploadedFile store(Long ownerId, String originalName, String contentType, InputStream content,
                              String description) {
        User owner = users.findById(ownerId).orElseThrow(() -> new NoSuchElementException("No user " + ownerId));
        String storedName = UUID.randomUUID().toString();
        Path target = uploadDirectory.resolve(storedName);
        long size = copy(content, target);
        if (size > maxSizeBytes) {
            deleteQuietly(target);
            throw new IllegalArgumentException("File is larger than " + maxSizeBytes + " bytes");
        }
        UploadedFile file = new UploadedFile(owner, sanitizeFileName(originalName), storedName,
                contentType, size, blankToNull(description));
        return files.save(file);
    }

    @Transactional(readOnly = true)
    public List<UploadedFile> findByOwner(Long ownerId) {
        return files.findByOwner(ownerId);
    }

    @Transactional(readOnly = true)
    public Optional<UploadedFile> findForOwner(Long fileId, Long ownerId) {
        return files.findByIdAndOwner(fileId, ownerId);
    }

    /** Location of the bytes of a stored file on disk. */
    public Path pathOf(UploadedFile file) {
        Path path = uploadDirectory.resolve(file.getStoredName()).normalize();
        if (!path.startsWith(uploadDirectory)) {
            throw new IllegalStateException("Stored file outside upload directory: " + file.getStoredName());
        }
        return path;
    }

    /** @return {@code true} if the file existed and belonged to the owner */
    public boolean delete(Long fileId, Long ownerId) {
        Optional<UploadedFile> file = files.findByIdAndOwner(fileId, ownerId);
        file.ifPresent(found -> {
            files.delete(found);
            deleteQuietly(pathOf(found));
        });
        return file.isPresent();
    }

    @Transactional(readOnly = true)
    public long count() {
        return files.count();
    }

    @Transactional(readOnly = true)
    public long totalBytes() {
        return files.totalBytes();
    }

    /**
     * Keeps only the last path segment (old browsers send "C:\Users\me\file.txt"), removes control
     * characters and limits the length.
     */
    static String sanitizeFileName(String originalName) {
        String name = originalName == null ? "" : originalName;
        name = name.substring(Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\')) + 1);
        name = name.replaceAll("[\\p{Cntrl}]", "").trim();
        if (name.isEmpty()) {
            name = "unnamed";
        }
        return name.length() > MAX_NAME_LENGTH ? name.substring(name.length() - MAX_NAME_LENGTH) : name;
    }

    private static long copy(InputStream content, Path target) {
        try (InputStream in = content) {
            return Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            deleteQuietly(target);
            throw new UncheckedIOException("Could not store uploaded file", e);
        }
    }

    private static void createDirectory(Path directory) {
        try {
            Files.createDirectories(directory);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot create upload directory " + directory, e);
        }
    }

    private static void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            LOG.warn("Could not delete {}", path, e);
        }
    }

    private static String blankToNull(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }
}
