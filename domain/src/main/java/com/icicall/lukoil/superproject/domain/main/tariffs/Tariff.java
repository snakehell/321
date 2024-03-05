package com.icicall.lukoil.superproject.domain.main.tariffs;

import com.icicall.lukoil.superproject.domain.main.currencies.Currency;
import com.icicall.lukoil.superproject.domain.main.enums.Unit;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import com.icicall.lukoil.superproject.domain.main.utils.AudClass;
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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Тариф.
 */
@Entity
@Table(name = "tariffs")
@Audited
@AudClass(technical = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Tariff {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Тарифный участок.
     */
    @ManyToOne
    @JoinColumn(name = "tariff_section_id")
    TariffSection tariffSection;

    /**
     * Дата начала действия тарифа.
     */
    @Column(name = "start_date")
    LocalDate startDate;

    /**
     * Услуга (справочник "ТМЦ и Услуги").
     */
    @ManyToOne
    @JoinColumn(name = "service_type_id")
    MaterialTechnicalResource serviceType;

    /**
     * Цена.
     */
    @Column(name = "price", precision = 19, scale = 4)
    BigDecimal price;

    /**
     * Размерность.
     */
    @Column(name = "unit")
    @Enumerated(EnumType.STRING)
    Unit unit;

    /**
     * Валюта.
     */
    @ManyToOne
    @JoinColumn(name = "currency_id")
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    Currency currency;

    /**
     * Признак ручного создания.
     */
    @Column(name = "manually", nullable = false)
    boolean manually = false;
}
