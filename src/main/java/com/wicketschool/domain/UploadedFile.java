package com.wicketschool.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Metadata of a file uploaded by a member. The bytes themselves live on disk under a random
 * {@link #getStoredName() stored name}, so a malicious original file name can never be used to
 * write outside the upload directory.
 */
@Entity
@Table(name = "uploaded_file")
public class UploadedFile extends BaseEntity {

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(nullable = false, length = 255)
    private String originalName;

    @Column(nullable = false, unique = true, length = 64)
    private String storedName;

    @Column(length = 120)
    private String contentType;

    @Column(nullable = false)
    private long sizeBytes;

    @Column(length = 255)
    private String description;

    @Column(nullable = false)
    private LocalDateTime uploadedAt;

    protected UploadedFile() {
        // for JPA
    }

    public UploadedFile(User owner, String originalName, String storedName, String contentType,
                        long sizeBytes, String description) {
        this.owner = owner;
        this.originalName = originalName;
        this.storedName = storedName;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.description = description;
        this.uploadedAt = LocalDateTime.now();
    }

    public User getOwner() {
        return owner;
    }

    public String getOriginalName() {
        return originalName;
    }

    public String getStoredName() {
        return storedName;
    }

    public String getContentType() {
        return contentType;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
}
