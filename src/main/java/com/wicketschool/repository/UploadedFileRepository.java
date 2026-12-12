package com.wicketschool.repository;

import com.wicketschool.domain.UploadedFile;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class UploadedFileRepository extends AbstractJpaRepository<UploadedFile> {

    public UploadedFileRepository() {
        super(UploadedFile.class);
    }

    public List<UploadedFile> findByOwner(long ownerId) {
        return entityManager
                .createQuery("select f from UploadedFile f where f.owner.id = :ownerId order by f.uploadedAt desc, f.id desc",
                        UploadedFile.class)
                .setParameter("ownerId", ownerId)
                .getResultList();
    }

    /** Finds a file only if it belongs to the given owner - the core of our "who may download" rule. */
    public Optional<UploadedFile> findByIdAndOwner(long fileId, long ownerId) {
        return entityManager
                .createQuery("select f from UploadedFile f where f.id = :fileId and f.owner.id = :ownerId",
                        UploadedFile.class)
                .setParameter("fileId", fileId)
                .setParameter("ownerId", ownerId)
                .getResultStream()
                .findFirst();
    }

    public long totalBytes() {
        Long total = entityManager
                .createQuery("select coalesce(sum(f.sizeBytes), 0) from UploadedFile f", Long.class)
                .getSingleResult();
        return total == null ? 0 : total;
    }
}
