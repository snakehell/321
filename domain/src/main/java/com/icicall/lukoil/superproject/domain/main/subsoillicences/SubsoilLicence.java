package com.icicall.lukoil.superproject.domain.main.subsoillicences;

import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.enums.LicenceStatus;
import com.icicall.lukoil.superproject.domain.main.subsoiltracts.SubsoilTract;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Лицензия на использование недр.
 */
@Entity
@Table(name = "subsoil_licences")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class SubsoilLicence {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Код лицензии в ИС «Недропользование 2».
     */
    @Column(name = "external_id", nullable = false)
    @NotNull
    Integer externalId;

    /**
     * Код НСИ лицензии.
     */
    @Column(name = "code", nullable = false)
    @NotNull
    Integer code;

    /**
     * Общество-недропользователя из справочника компаний.
     */
    @ManyToOne
    @JoinColumn(name = "right_holder_id")
    Counterparty rightHolder;

    /**
     * Код общества исторического.
     */
    @Column(name = "historical_right_holder_code")
    Integer historicalRightHolderCode;

    /**
     * Номер лицензии.
     */
    @Column(name = "number", nullable = false)
    @NotNull
    Integer number;

    /**
     * Серия лицензии.
     */
    @Column(name = "series", nullable = false)
    @NotNull
    String series;

    /**
     * Код вида лицензии.
     */
    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    SubsoilLicenceType type;

    /**
     * Лицензионный участок.
     */
    @ManyToOne
    @JoinColumn(name = "tract_id", nullable = false)
    @NotNull
    SubsoilTract subsoilTract;

    /**
     * Название участка по лицензии.
     */
    @Column(name = "tract_licence_name", nullable = false)
    @NotBlank
    String tractLicenceName;

    /**
     * Дата начала (по лицензионному соглашению).
     */
    @Column(name = "start_date", nullable = false)
    @NotNull
    LocalDate startDate;

    /**
     * Дата окончания (по лицензионному соглашению).
     */
    @Column(name = "end_date", nullable = false)
    @NotNull
    LocalDate endDate;

    /**
     * Дата окончания (с учетом дополнений).
     */
    @Column(name = "addition_end_date", nullable = false)
    @NotNull
    LocalDate additionEndDate;

    /**
     * Статус лицензии.
     */
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    LicenceStatus status;
}
