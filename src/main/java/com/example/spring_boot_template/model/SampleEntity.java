package com.example.spring_boot_template.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity representing a sample domain object, mapped to the 'samples' table.
 * Includes rowHash for deduplication enforcement.
 * This is a template entity - customize fields for your domain.
 */
@Entity
@Table(
        name = "samples",
        indexes = {
                @Index(name = "idx_category", columnList = "category"),
                @Index(name = "idx_status", columnList = "status"),
                @Index(name = "idx_type", columnList = "type"),
                @Index(name = "uniq_sample_hash", columnList = "row_hash, category", unique = true)
        }
)
public class SampleEntity {

    private static final Logger logger = LoggerFactory.getLogger(SampleEntity.class);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 255)
    @Column(nullable = false)
    private String name;

    @NotBlank
    @Size(max = 500)
    @Column(nullable = false)
    private String description;

    @NotNull
    @DecimalMin(value = "0.00", inclusive = true)
    @Digits(integer = 12, fraction = 2)
    @Column(nullable = false)
    private BigDecimal value;

    @NotBlank
    @Size(max = 128)
    @Column(nullable = false)
    private String category;

    @NotBlank
    @Size(max = 32)
    @Column(nullable = false)
    private String type;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private LocalDate createdDate;

    @Size(max = 64)
    private String status;

    private LocalDateTime createdTime;

    @Size(max = 64)
    @Column(name = "row_hash", length = 64, unique = true)
    private String rowHash;

    /**
     * Default constructor.
     * Logs entity creation.
     */
    public SampleEntity() {
        logger.info("SampleEntity instantiated via default constructor");
    }

    /**
     * All-args constructor for entity instantiation.
     */
    public SampleEntity(String name, String description, BigDecimal value, String category, String type,
                        LocalDate createdDate, String status, LocalDateTime createdTime, String rowHash) {
        logger.info("SampleEntity instantiated with name={}, value={}, category={}", name, value, category);
        this.name = name;
        this.description = description;
        this.value = value;
        this.category = category;
        this.type = type;
        this.createdDate = createdDate;
        this.status = status;
        this.createdTime = createdTime;
        this.rowHash = rowHash;
    }

    // Getters and setters with logging for all field changes

    public Long getId() {
        logger.debug("getId called, returning {}", id);
        return id;
    }

    public void setId(Long id) {
        logger.debug("setId called with {}", id);
        this.id = id;
    }

    public String getName() {
        logger.debug("getName called, returning {}", name);
        return name;
    }

    public void setName(String name) {
        logger.debug("setName called with {}", name);
        this.name = name;
    }

    public String getDescription() {
        logger.debug("getDescription called, returning {}", description);
        return description;
    }

    public void setDescription(String description) {
        logger.debug("setDescription called with {}", description);
        this.description = description;
    }

    public BigDecimal getValue() {
        logger.debug("getValue called, returning {}", value);
        return value;
    }

    public void setValue(BigDecimal value) {
        logger.debug("setValue called with {}", value);
        this.value = value;
    }

    public String getCategory() {
        logger.debug("getCategory called, returning {}", category);
        return category;
    }

    public void setCategory(String category) {
        logger.debug("setCategory called with {}", category);
        this.category = category;
    }

    public String getType() {
        logger.debug("getType called, returning {}", type);
        return type;
    }

    public void setType(String type) {
        logger.debug("setType called with {}", type);
        this.type = type;
    }

    public LocalDate getCreatedDate() {
        logger.debug("getCreatedDate called, returning {}", createdDate);
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        logger.debug("setCreatedDate called with {}", createdDate);
        this.createdDate = createdDate;
    }

    public String getStatus() {
        logger.debug("getStatus called, returning {}", status);
        return status;
    }

    public void setStatus(String status) {
        logger.debug("setStatus called with {}", status);
        this.status = status;
    }

    public LocalDateTime getCreatedTime() {
        logger.debug("getCreatedTime called, returning {}", createdTime);
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        logger.debug("setCreatedTime called with {}", createdTime);
        this.createdTime = createdTime;
    }

    public String getRowHash() {
        logger.debug("getRowHash called, returning {}", rowHash);
        return rowHash;
    }

    public void setRowHash(String rowHash) {
        logger.debug("setRowHash called with {}", rowHash);
        this.rowHash = rowHash;
    }

    @Override
    public boolean equals(Object o) {
        logger.debug("equals called");
        if (this == o) return true;
        if (!(o instanceof SampleEntity that)) return false;
        return Objects.equals(rowHash, that.rowHash) &&
                Objects.equals(category, that.category);
    }

    @Override
    public int hashCode() {
        logger.debug("hashCode called");
        return Objects.hash(rowHash, category);
    }

    @Override
    public String toString() {
        logger.debug("toString called");
        return "SampleEntity{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", value=" + value +
                ", category='" + category + '\'' +
                ", type='" + type + '\'' +
                ", createdDate=" + createdDate +
                ", status='" + status + '\'' +
                ", createdTime=" + createdTime +
                ", rowHash='" + rowHash + '\'' +
                '}';
    }
}
