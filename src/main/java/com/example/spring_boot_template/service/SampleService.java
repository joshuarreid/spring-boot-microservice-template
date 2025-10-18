package com.example.spring_boot_template.service;

import com.example.spring_boot_template.model.SampleEntity;
import com.example.spring_boot_template.repository.SampleRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Service layer for SampleEntity CRUD with deduplication and robust logging.
 * All methods propagate X-Transaction-ID for traceability and error handling.
 * This is a template service - customize business logic for your domain.
 */
@Service
public class SampleService {

    private static final Logger logger = LoggerFactory.getLogger(SampleService.class);

    @Autowired
    private final SampleRepository repository;

    public SampleService(SampleRepository repository) {
        this.repository = repository;
    }

    /**
     * Exception thrown for duplicate samples.
     */
    public static class DuplicateSampleException extends RuntimeException {
        public DuplicateSampleException(String message) { super(message); }
    }

    /**
     * Exception thrown when a sample is not found.
     */
    public static class SampleNotFoundException extends RuntimeException {
        public SampleNotFoundException(String message) { super(message); }
    }

    /**
     * Create a new SampleEntity, enforcing deduplication by row hash.
     * Sets createdDate to current date if not provided.
     * @param sample The sample to create.
     * @param transactionId The propagated X-Transaction-ID for logging.
     * @return The created sample.
     */
    @Transactional
    public SampleEntity createSample(SampleEntity sample, String transactionId) {
        logger.info("createSample entered. transactionId={}, payload={}", transactionId, sample);

        // If createdDate is null, set to current date
        if (sample.getCreatedDate() == null) {
            LocalDate now = LocalDate.now();
            logger.info("createdDate not provided, setting to current date: {}. transactionId={}", now, transactionId);
            sample.setCreatedDate(now);
        }

        sample.setCreatedTime(LocalDateTime.now());
        sample.setRowHash(generateRowHash(sample));
        logger.debug("Generated rowHash for sample. transactionId={}, rowHash={}", transactionId, sample.getRowHash());

        // Check for duplicate by rowHash and category
        Optional<SampleEntity> existing = repository.findByRowHashAndCategory(sample.getRowHash(), sample.getCategory());
        if (existing.isPresent()) {
            logger.warn("Duplicate sample detected. transactionId={}, rowHash={}, category={}", transactionId, sample.getRowHash(), sample.getCategory());
            throw new DuplicateSampleException("Sample already exists for this category.");
        }

        try {
            SampleEntity saved = repository.save(sample);
            logger.info("Sample created successfully. transactionId={}, id={}", transactionId, saved.getId());
            return saved;
        } catch (DataIntegrityViolationException e) {
            logger.error("Data integrity violation on create. transactionId={}, error={}", transactionId, e.getMessage(), e);
            throw new DuplicateSampleException("Sample already exists for this category.");
        } catch (Exception e) {
            logger.error("Unexpected error on createSample. transactionId={}, error={}", transactionId, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Get all samples, with optional filters.
     * @param category Optional category filter.
     * @param status Optional status filter.
     * @param type Optional type filter.
     * @param transactionId X-Transaction-ID for logging.
     * @return List of SampleEntity matching filters.
     */
    @Transactional
    public List<SampleEntity> getSamples(String category, String status, String type, String transactionId) {
        logger.info("getSamples entered. transactionId={}, filters: category={}, status={}, type={}",
                transactionId, category, status, type);

        List<SampleEntity> results;
        if (category != null || status != null || type != null) {
            results = repository.findByFilters(category, status, type);
            logger.debug("Filtered samples fetched. transactionId={}, count={}", transactionId, results.size());
        } else {
            results = repository.findAll();
            logger.debug("All samples fetched. transactionId={}, count={}", transactionId, results.size());
        }
        logger.info("getSamples successful. transactionId={}, resultCount={}", transactionId, results.size());
        return results;
    }

    /**
     * Get a sample by ID.
     * @param id Sample ID.
     * @param transactionId X-Transaction-ID for logging.
     * @return SampleEntity if found.
     */
    @Transactional
    public SampleEntity getSample(Long id, String transactionId) {
        logger.info("getSample entered. transactionId={}, id={}", transactionId, id);
        Optional<SampleEntity> found = repository.findById(id);
        if (found.isPresent()) {
            logger.info("getSample successful. transactionId={}, id={}", transactionId, id);
            return found.get();
        } else {
            logger.warn("Sample not found. transactionId={}, id={}", transactionId, id);
            throw new SampleNotFoundException("Sample not found.");
        }
    }

    /**
     * Update an existing sample.
     * @param id Sample ID.
     * @param updated Updated sample fields.
     * @param transactionId X-Transaction-ID for logging.
     * @return Updated SampleEntity.
     */
    @Transactional
    public SampleEntity updateSample(Long id, SampleEntity updated, String transactionId) {
        logger.info("updateSample entered. transactionId={}, id={}, payload={}", transactionId, id, updated);

        Optional<SampleEntity> existingOpt = repository.findById(id);
        if (existingOpt.isEmpty()) {
            logger.warn("Sample not found for update. transactionId={}, id={}", transactionId, id);
            throw new SampleNotFoundException("Sample not found for update.");
        }
        SampleEntity existing = existingOpt.get();

        // Copy updatable fields
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setValue(updated.getValue());
        existing.setCategory(updated.getCategory());
        existing.setType(updated.getType());
        existing.setCreatedDate(updated.getCreatedDate());
        existing.setStatus(updated.getStatus());
        existing.setCreatedTime(updated.getCreatedTime());

        String newRowHash = generateRowHash(existing);
        existing.setRowHash(newRowHash);
        logger.debug("Generated new rowHash for updated sample. transactionId={}, rowHash={}", transactionId, newRowHash);

        // Check for duplicate if rowHash changes
        Optional<SampleEntity> duplicate = repository.findByRowHashAndCategory(newRowHash, existing.getCategory());
        if (duplicate.isPresent() && !duplicate.get().getId().equals(id)) {
            logger.warn("Duplicate sample detected on update. transactionId={}, rowHash={}, category={}", transactionId, newRowHash, existing.getCategory());
            throw new DuplicateSampleException("Sample already exists for this category.");
        }

        try {
            SampleEntity saved = repository.save(existing);
            logger.info("updateSample successful. transactionId={}, id={}", transactionId, id);
            return saved;
        } catch (DataIntegrityViolationException e) {
            logger.error("Data integrity violation on update. transactionId={}, error={}", transactionId, e.getMessage(), e);
            throw new DuplicateSampleException("Sample already exists for this category.");
        } catch (Exception e) {
            logger.error("Unexpected error on updateSample. transactionId={}, error={}", transactionId, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Delete a sample by ID.
     * @param id Sample ID.
     * @param transactionId X-Transaction-ID for logging.
     * @return true if deleted, false if not found.
     */
    @Transactional
    public boolean deleteSample(Long id, String transactionId) {
        logger.info("deleteSample entered. transactionId={}, id={}", transactionId, id);
        Optional<SampleEntity> existing = repository.findById(id);
        if (existing.isEmpty()) {
            logger.warn("Sample not found for delete. transactionId={}, id={}", transactionId, id);
            return false;
        }
        try {
            repository.deleteById(id);
            logger.info("deleteSample successful. transactionId={}, id={}", transactionId, id);
            return true;
        } catch (Exception e) {
            logger.error("Error deleting sample. transactionId={}, id={}, error={}", transactionId, id, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Delete all samples.
     * @param transactionId X-Transaction-ID for logging.
     * @return Number of samples deleted.
     */
    public long deleteAllSamples(String transactionId) {
        logger.info("deleteAllSamples entered. transactionId={}", transactionId);
        long count = repository.count();
        if (count == 0) {
            logger.info("No samples to delete. transactionId={}", transactionId);
            return 0L;
        }
        try {
            repository.deleteAll();
            logger.info("All samples deleted. transactionId={}, deletedCount={}", transactionId, count);
            return count;
        } catch (Exception e) {
            logger.error("Error deleting all samples. transactionId={}, error={}", transactionId, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Generate SHA-256 row hash for deduplication.
     * Includes key fields: name, description, value, category, type, createdDate.
     * @param sample SampleEntity to hash.
     * @return SHA-256 hash string.
     */
    public String generateRowHash(SampleEntity sample) {
        logger.debug("generateRowHash entered for sample: name={}, category={}, value={}, type={}, createdDate={}",
                sample.getName(), sample.getCategory(), sample.getValue(), sample.getType(), sample.getCreatedDate());
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            String raw = String.join("|",
                    safe(sample.getName()),
                    safe(sample.getDescription()),
                    safeAmount(sample.getValue()),
                    safe(sample.getCategory()),
                    safe(sample.getType()),
                    safeDate(sample.getCreatedDate())
            );
            byte[] hash = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            try (Formatter formatter = new Formatter()) {
                for (byte b : hash) {
                    formatter.format("%02x", b);
                }
                String result = formatter.toString();
                logger.debug("generateRowHash successful. raw={}, hash={}", raw, result);
                return result;
            }
        } catch (Exception e) {
            logger.error("Error generating rowHash. error={}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate row hash", e);
        }
    }

    /**
     * Bulk imports samples from a CSV file with deduplication and error reporting.
     * Each row is mapped, validated, hashed, and checked for duplicates before insert.
     * Returns summary of results.
     */
    @Transactional
    public BulkImportResult bulkImportSamples(MultipartFile file, String category, String transactionId) {
        logger.info("bulkImportSamples entered. transactionId={}, category={}", transactionId, category);

        int insertedCount = 0;
        int duplicateCount = 0;
        List<Map<String, Object>> errors = new ArrayList<>();

        // TODO: Implement CSV parsing logic similar to BudgetTransactionCsvImporter
        // For now, return empty result
        logger.warn("bulkImportSamples not yet implemented. transactionId={}", transactionId);

        logger.info("bulkImportSamples completed. transactionId={}, insertedCount={}, duplicateCount={}, errorCount={}",
                transactionId, insertedCount, duplicateCount, errors.size());
        return new BulkImportResult(insertedCount, duplicateCount, errors);
    }

    /**
     * Result object for bulk import summary.
     */
    public static class BulkImportResult {
        private final int insertedCount;
        private final int duplicateCount;
        private final List<Map<String, Object>> errors;

        public BulkImportResult(int insertedCount, int duplicateCount, List<Map<String, Object>> errors) {
            this.insertedCount = insertedCount;
            this.duplicateCount = duplicateCount;
            this.errors = errors;
        }

        public int getInsertedCount() { return insertedCount; }
        public int getDuplicateCount() { return duplicateCount; }
        public List<Map<String, Object>> getErrors() { return errors; }
    }

    // Helper methods for safely formatting values
    private String safe(String val) { return val == null ? "" : val.trim().toLowerCase(); }
    private String safeAmount(BigDecimal val) { return val == null ? "" : val.setScale(2, BigDecimal.ROUND_HALF_UP).toString(); }
    private String safeDate(LocalDate val) { return val == null ? "" : val.toString(); }
}