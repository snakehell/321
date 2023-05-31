package com.icicall.lukoil.superproject.domain.main;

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
import java.time.Instant;

/**
 * Данные об утверждение документа пользователем.
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Approval {

    /**
     * Статус утверждения.
     */
    @Column(name = "approval_status")
    @Enumerated(EnumType.STRING)
    Status status = Status.DRAFT;

    /**
     * Метка времени присвоения статуса.
     */
    @Column(name = "approval_status_timestamp")
    Instant timestamp = Instant.now();

    public enum Status {
        DRAFT,
        APPROVED
    }
}
