package com.example.spring_boot_template.repository;

import com.example.spring_boot_template.model.SampleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for SampleEntity CRUD and queries.
 * All queries can be logged in the service layer.
 */
@Repository
public interface SampleRepository extends JpaRepository<SampleEntity, Long> {

    /**
     * Find a sample by row hash and category for deduplication.
     */
    @Query("SELECT s FROM SampleEntity s WHERE s.rowHash = :rowHash AND s.category = :category")
    Optional<SampleEntity> findByRowHashAndCategory(@Param("rowHash") String rowHash,
                                                    @Param("category") String category);

    /**
     * Filter samples by optional fields. If a field is null, it is not used as a filter.
     * You can call this method from service with any combination of params.
     */
    @Query("SELECT s FROM SampleEntity s WHERE " +
            "(:category IS NULL OR s.category = :category) AND " +
            "(:status IS NULL OR s.status = :status) AND " +
            "(:type IS NULL OR s.type = :type)")
    List<SampleEntity> findByFilters(@Param("category") String category,
                                     @Param("status") String status,
                                     @Param("type") String type);

    /**
     * Find samples by category only.
     */
    List<SampleEntity> findByCategory(String category);

    /**
     * Find samples by status only.
     */
    List<SampleEntity> findByStatus(String status);

    /**
     * Find samples by type only.
     */
    List<SampleEntity> findByType(String type);
}