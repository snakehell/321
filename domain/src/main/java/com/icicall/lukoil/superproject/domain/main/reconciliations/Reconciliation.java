package com.icicall.lukoil.superproject.domain.main.reconciliations;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Сверка данных актов.
 */
@Entity
@Table(name = "reconciliations")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@EntityListeners(AuditingEntityListener.class)
public class Reconciliation {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Дата/время создания.
     */
    @Column(name = "created_timestamp", nullable = false)
    @CreatedDate
    Instant createdTimestamp;

    /**
     * Дата, за которую проходит сверка.
     */
    @Column(name = "date", nullable = false)
    @NotNull
    LocalDate date;

    /**
     * Признак исключения из обработки.
     */
    @Column(name = "suspended", nullable = false)
    boolean suspended = false;
}
