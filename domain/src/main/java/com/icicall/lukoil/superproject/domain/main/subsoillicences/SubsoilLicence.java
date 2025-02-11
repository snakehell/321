package com.icicall.lukoil.superproject.domain.main.subsoillicences;

import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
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
 * Лицензии (Справочник КССС "Лицензии").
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
     * Код КССС лицензии.
     */
    @Column(name = "code", nullable = false, unique = true)
    @NotNull
    @EqualsAndHashCode.Include
    Integer code;

    /**
     * Отображаемое наименование.
     */
    @Column(name = "name", nullable = false)
    @NotBlank
    String name;

    /**
     * Компания, получившая лицензию.
     */
    @ManyToOne
    @JoinColumn(name = "company_id")
    Counterparty company;

    /**
     * Статус лицензии.
     */
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    SubsoilLicenceStatus status;

    /**
     * Тип лицензии.
     */
    @Column(name = "type")
    @Enumerated(EnumType.STRING)
    SubsoilLicenceType type;

    /**
     * Дата заключения лицензионного договора.
     */
    @Column(name = "conclusion_date")
    LocalDate conclusionDate;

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
     * Описание лицензии.
     */
    @Column(name = "remark")
    String remark;

    /**
     * Участок недропользования.
     */
    @ManyToOne
    @JoinColumn(name = "tract_id", nullable = false)
    @NotNull
    SubsoilTract subsoilTract;

    /**
     * Индекс серии лицензии.
     */
    @Column(name = "series", nullable = false)
    @NotBlank
    String series;

    /**
     * Номер лицензии.
     */
    @Column(name = "number", nullable = false)
    @NotBlank
    String number;

    /**
     * Вид лицензии.
     */
    @Column(name = "kind", nullable = false)
    @NotBlank
    String kind;

    /**
     * Запись блокирована.
     */
    @Column(name = "blocked")
    Boolean blocked;

    /**
     * Дата завершения лицензионного договора согласно бланку лицензии.
     */
    @Column(name = "document_end_date")
    LocalDate documentEndDate;
}
