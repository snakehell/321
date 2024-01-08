package com.icicall.lukoil.superproject.domain.main.uploads;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.validation.constraints.NotNull;
import java.time.Instant;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProcessingStatus {

    /**
     * Статус обработки.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "processing_status", nullable = false)
    Status status;

    /**
     * Дата и время проставления статуса.
     */
    @Column(name = "processing_timestamp", nullable = false)
    @NotNull
    Instant timestamp;

    /**
     * Описание результата обработки.
     */
    @Column(name = "processing_description")
    String description;

    public enum Status {
        UPLOAD_FAILED,
        UPLOADED,
        FAILED,
        PROCESSED
    }
}
