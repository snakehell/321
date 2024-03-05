package com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration;

import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import com.icicall.lukoil.superproject.domain.main.utils.AudClass;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Позиции актов слива, отгрузки и перевалки.
 */
@Entity
@Table(name = "st_transshipment_act_positions")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@AudClass(technical = true, hidden = true)
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class StTransshipmentActPosition {
    /**
     * Уникальный идентификатор позиции документа.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    @ManyToOne
    @JoinColumn(name = "act_id", nullable = false)
    @NotNull
    StTransshipmentAct transshipmentAct;

    /**
     * Номер квитанции.
     * OIJ_EL_TKT_KEY/OIJ_EL_TKT_POSNR/OIJ_EL_TKT_VERSION/OIJ_EL_TKT_PURPOSE
     */
    @Column(name = "external_code")
    String externalCode;

    /**
     * Системный номер сбытового заказа (заявка).
     */
    @Column(name = "order_number")
    String order;

    /**
     * Номер материала (код продукта справочника КССС «Продукты»).
     */
    @ManyToOne
    @JoinColumn(name = "material_id", nullable = false)
    @NotNull
    MaterialTechnicalResource material;

    /**
     * Плановая партия из СУПер-Т.
     */
    @Column(name = "plan_batch_number")
    String planBatchNumber;

    /**
     * Признак удаления.
     * Передача в WS S4HANA:
     * X - удалено
     * пусто - не удалено
     */
    @Column(name = "deleted", nullable = false)
    boolean deleted;

    /**
     * Идентификатор танкера (код танкера справочника СУПер «Танкеры»).
     */
    @Column(name = "vehicle_code")
    String vehicleCode;

    /**
     * Номер/наименование транспортного средства.
     */
    @Column(name = "vehicle_number")
    String vehicleNumber;

    /**
     * Индикатор переадресации.
     */
    @Column(name = "route_change_indicator")
    Boolean routeChangeIndicator;

    /**
     * Масса нетто.
     */
    @Column(name = "quantity_net", nullable = false)
    @NotNull
    BigDecimal quantityNet;

    /**
     * Единица измерения массы (код единицы измерения справочника КССС «Единицы измерения»).
     */
    @ManyToOne
    @JoinColumn(name = "uom_id", nullable = false)
    @NotNull
    Uom uom;

    /**
     * Номер МП.
     */
    @Column(name = "route_telegram_number")
    String routeTelegramNumber;

    /**
     * Дата МП.
     */
    @Column(name = "route_telegram_date")
    LocalDate routeTelegramDate;

    /**
     * Номер контейнера.
     */
    @Column(name = "container_number")
    String containerNumber;

    /**
     * Номер грузовой таможенной декларации.
     */
    @Column(name = "customs_cargo_declaration")
    String customsCargoDeclaration;

    /**
     * Номер документа предыдущего плеча (отгрузка).
     */
    @Column(name = "act_number_previous")
    String actNumberPrevious;

    /**
     * Дата документа предыдущего плеча (отгрузка).
     */
    @Column(name = "act_date_previous")
    LocalDate actDatePrevious;

    /**
     * Идентификатор танкера предыдущего плеча (отгрузка, код танкера справочника СУПер «Танкеры»).
     */
    @Column(name = "vehicle_code_previous")
    String vehicleCodePrevious;

    /**
     * Номер/наименование транспортного средства предыдущего плеча (отгрузка).
     */
    @Column(name = "vehicle_number_previous")
    String vehicleNumberPrevious;

    /**
     * Плановая партия из СУПер-Т.
     */
    @Column(name = "inventory_batch_prev")
    String inventoryBatchPrev;

    /**
     * Дополнительные ЕИ.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "actPosition", orphanRemoval = true)
    Set<StAdditionalUom> additionalUoms = new HashSet<>();
}
