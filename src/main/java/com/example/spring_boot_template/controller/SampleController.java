package com.example.spring_boot_template.controller;

import com.example.spring_boot_template.model.SampleEntity;
import com.example.spring_boot_template.service.SampleService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST controller for CRUD operations on SampleEntity.
 * Centralized logging and error handling, propagates X-Transaction-ID.
 * This is a template controller - replace SampleEntity with your domain entity.
 */
@RestController
@RequestMapping("/api/samples")
public class SampleController {

    private static final Logger logger = LoggerFactory.getLogger(SampleController.class);

    @Autowired
    private final SampleService sampleService;

    public SampleController(SampleService sampleService) {
        this.sampleService = sampleService;
    }

    /**
     * Create a sample entity.
     * @param sample SampleEntity payload.
     * @param transactionId X-Transaction-ID header for traceability.
     * @return ResponseEntity with created entity or error.
     */
    @PostMapping
    public ResponseEntity<?> createSample(
            @Valid @RequestBody SampleEntity sample,
            @RequestHeader(value = "X-Transaction-ID", required = false) String transactionId) {

        logger.info("createSample entered. transactionId={}, payload={}", transactionId, sample);

        try {
            SampleEntity created = sampleService.createSample(sample, transactionId);
            logger.info("Sample created successfully. transactionId={}, id={}", transactionId, created.getId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .header("X-Transaction-ID", transactionId)
                    .body(created);
        } catch (SampleService.DuplicateSampleException e) {
            logger.warn("Duplicate sample detected. transactionId={}, error={}", transactionId, e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .header("X-Transaction-ID", transactionId)
                    .body(new ErrorResponse(HttpStatus.CONFLICT.value(), "DUPLICATE_SAMPLE", e.getMessage(), transactionId));
        } catch (Exception e) {
            logger.error("Error creating sample. transactionId={}, error={}", transactionId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .header("X-Transaction-ID", transactionId)
                    .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "CREATE_ERROR", "Unexpected error", transactionId));
        }
    }

    /**
     * Get all samples, with optional filters.
     * @param category Optional filter.
     * @param status Optional filter.
     * @param type Optional filter.
     * @param transactionId X-Transaction-ID header.
     * @return List of SampleEntity.
     */
    @GetMapping
    public ResponseEntity<?> getSamples(
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "type", required = false) String type,
            @RequestHeader(value = "X-Transaction-ID", required = false) String transactionId) {

        logger.info("getSamples entered. transactionId={}, filters: category={}, status={}, type={}",
                transactionId, category, status, type);

        try {
            List<SampleEntity> samples = sampleService.getSamples(category, status, type, transactionId);
            logger.info("getSamples successful. transactionId={}, resultCount={}", transactionId, samples.size());
            return ResponseEntity.ok()
                    .header("X-Transaction-ID", transactionId)
                    .body(samples);
        } catch (Exception e) {
            logger.error("Error fetching samples. transactionId={}, error={}", transactionId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .header("X-Transaction-ID", transactionId)
                    .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "LIST_ERROR", "Unexpected error", transactionId));
        }
    }

    /**
     * Get sample by ID.
     * @param id Sample ID.
     * @param transactionId X-Transaction-ID header.
     * @return SampleEntity or error.
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getSample(
            @PathVariable Long id,
            @RequestHeader(value = "X-Transaction-ID", required = false) String transactionId) {

        logger.info("getSample entered. transactionId={}, id={}", transactionId, id);

        try {
            SampleEntity sample = sampleService.getSample(id, transactionId);
            if (sample == null) {
                logger.warn("Sample not found. transactionId={}, id={}", transactionId, id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .header("X-Transaction-ID", transactionId)
                        .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), "NOT_FOUND", "Sample not found", transactionId));
            }
            logger.info("getSample successful. transactionId={}, id={}", transactionId, id);
            return ResponseEntity.ok()
                    .header("X-Transaction-ID", transactionId)
                    .body(sample);
        } catch (Exception e) {
            logger.error("Error getting sample. transactionId={}, error={}", transactionId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .header("X-Transaction-ID", transactionId)
                    .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "GET_ERROR", "Unexpected error", transactionId));
        }
    }

    /**
     * Update a sample.
     * @param id Sample ID.
     * @param sample Updated fields.
     * @param transactionId X-Transaction-ID header.
     * @return Updated sample or error.
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateSample(
            @PathVariable Long id,
            @Valid @RequestBody SampleEntity sample,
            @RequestHeader(value = "X-Transaction-ID", required = false) String transactionId) {

        logger.info("updateSample entered. transactionId={}, id={}, payload={}", transactionId, id, sample);

        try {
            SampleEntity updated = sampleService.updateSample(id, sample, transactionId);
            if (updated == null) {
                logger.warn("Sample not found for update. transactionId={}, id={}", transactionId, id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .header("X-Transaction-ID", transactionId)
                        .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), "NOT_FOUND", "Sample not found for update", transactionId));
            }
            logger.info("updateSample successful. transactionId={}, id={}", transactionId, id);
            return ResponseEntity.ok()
                    .header("X-Transaction-ID", transactionId)
                    .body(updated);
        } catch (SampleService.DuplicateSampleException e) {
            logger.warn("Duplicate sample on update. transactionId={}, error={}", transactionId, e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .header("X-Transaction-ID", transactionId)
                    .body(new ErrorResponse(HttpStatus.CONFLICT.value(), "DUPLICATE_SAMPLE", e.getMessage(), transactionId));
        } catch (Exception e) {
            logger.error("Error updating sample. transactionId={}, error={}", transactionId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .header("X-Transaction-ID", transactionId)
                    .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "UPDATE_ERROR", "Unexpected error", transactionId));
        }
    }

    /**
     * Delete a sample.
     * @param id Sample ID.
     * @param transactionId X-Transaction-ID header.
     * @return Success or error response.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSample(
            @PathVariable Long id,
            @RequestHeader(value = "X-Transaction-ID", required = false) String transactionId) {

        logger.info("deleteSample entered. transactionId={}, id={}", transactionId, id);

        try {
            boolean deleted = sampleService.deleteSample(id, transactionId);
            if (!deleted) {
                logger.warn("Sample not found for delete. transactionId={}, id={}", transactionId, id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .header("X-Transaction-ID", transactionId)
                        .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), "NOT_FOUND", "Sample not found for delete", transactionId));
            }
            logger.info("deleteSample successful. transactionId={}, id={}", transactionId, id);
            return ResponseEntity.noContent()
                    .header("X-Transaction-ID", transactionId)
                    .build();
        } catch (Exception e) {
            logger.error("Error deleting sample. transactionId={}, error={}", transactionId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .header("X-Transaction-ID", transactionId)
                    .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "DELETE_ERROR", "Unexpected error", transactionId));
        }
    }

    /**
     * Deletes all samples.
     * @param transactionId X-Transaction-ID header.
     * @return Count of deleted samples.
     */
    @DeleteMapping()
    public ResponseEntity<?> deleteAllSamples(
            @RequestHeader(value = "X-Transaction-ID", required = false) String transactionId) {

        logger.info("deleteAllSamples entered. transactionId={}", transactionId);

        try {
            long deletedCount = sampleService.deleteAllSamples(transactionId);
            logger.info("deleteAllSamples successful. transactionId={}, deletedCount={}", transactionId, deletedCount);

            Map<String, Object> body = Map.of("deletedCount", deletedCount);
            return ResponseEntity.ok()
                    .header("X-Transaction-ID", transactionId)
                    .body(body);
        } catch (Exception e) {
            logger.error("Error deleting all samples. transactionId={}, error={}", transactionId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .header("X-Transaction-ID", transactionId)
                    .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "DELETE_ALL_ERROR", "Unexpected error", transactionId));
        }
    }

    /**
     * Uploads a CSV of samples for bulk import with deduplication and validation.
     * Accepts multipart form-data: file (CSV), category (required), and X-Transaction-ID (header).
     * Returns inserted count, duplicate count, and error details.
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadSamples(
            @RequestParam("file") MultipartFile file,
            @RequestParam("category") String category,
            @RequestHeader(value = "X-Transaction-ID", required = false) String transactionId) {

        logger.info("uploadSamples entered. transactionId={}, category={}", transactionId, category);

        try {
            SampleService.BulkImportResult result = sampleService.bulkImportSamples(
                    file, category, transactionId);

            logger.info("uploadSamples completed. transactionId={}, insertedCount={}, duplicateCount={}, errorCount={}",
                    transactionId, result.getInsertedCount(), result.getDuplicateCount(), result.getErrors().size());

            return ResponseEntity.ok()
                    .header("X-Transaction-ID", transactionId)
                    .body(result);
        } catch (Exception e) {
            logger.error("Error during uploadSamples. transactionId={}, error={}", transactionId, e.getMessage(), e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", HttpStatus.BAD_REQUEST.value());
            errorResponse.put("error", "CSV_IMPORT_ERROR");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("transactionId", transactionId);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .header("X-Transaction-ID", transactionId)
                    .body(errorResponse);
        }
    }

    /**
     * Error response format for all error cases.
     */
    private static class ErrorResponse {
        public final int status;
        public final String code;
        public final String message;
        public final String transactionId;

        public ErrorResponse(int status, String code, String message, String transactionId) {
            this.status = status;
            this.code = code;
            this.message = message;
            this.transactionId = transactionId;
        }
    }
}