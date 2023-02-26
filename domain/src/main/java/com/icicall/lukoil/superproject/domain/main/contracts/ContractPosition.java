package com.icicall.lukoil.superproject.domain.main.contracts;

import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Позиция контракта (Справочник ИСУ Лукойл «Контракты»).
 */
@Entity
@Table(name = "contract_positions")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ContractPosition {

    @Id
    @Column(columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    final UUID id = UUID.randomUUID();

    /**
     * Торговый документ.
     */
    @ManyToOne
    @JoinColumn(name = "contract_id", nullable = false)
    @NotNull
    Contract contract;

    /**
     * Позиция торгового документа.
     */
    @Column(name = "position_number", nullable = false)
    int positionNumber;

    /**
     * Продукт (справочник КССС "ТМЦ и услуги").
     */
    @ManyToOne
    @JoinColumn(name = "material_id", nullable = false)
    @NotNull
    MaterialTechnicalResource material;

    /**
     * Договорное количество в ПЕ.
     */
    @Column(name = "quantity", nullable = false)
    @NotNull
    BigDecimal quantity;

    /**
     * Продажная ЕИ.
     */
    @ManyToOne
    @JoinColumn(name = "uom_id", nullable = false)
    @NotNull
    Uom uom;

    /**
     * Инкотермс, часть 1.
     */
    @ManyToOne
    @JoinColumn(name = "supply_condition_id")
    SupplyCondition supplyCondition;

    /**
     * Инкотермс, часть 2.
     */
    @ManyToOne
    @JoinColumn(name = "supply_direction_id")
    SupplyDirection supplyDirection;

    /**
     * Признак удаления (X - удалено, пусто - не удалено).
     */
    @Column(name = "deleted", nullable = false)
    boolean deleted;
}
