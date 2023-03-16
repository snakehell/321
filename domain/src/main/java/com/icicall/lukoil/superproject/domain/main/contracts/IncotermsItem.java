package com.icicall.lukoil.superproject.domain.main.contracts;

import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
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
import java.util.UUID;

/**
 * Условия инкотермс для позиций контракта (Справочник ИСУ Лукойл «Контракты»).
 */
@Entity
@Table(name = "contract_position_incoterms")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class IncotermsItem {

    @Id
    @Column(columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    final UUID id = UUID.randomUUID();

    /**
     * Торговый документ.
     */
    @ManyToOne
    @JoinColumn(name = "contract_position_id", nullable = false)
    @NotNull
    ContractPosition contractPosition;

    /**
     * Инкотермс, версия (год ввода).
     */
    @Column(name = "version")
    String version;

    /**
     * Инкотермс, часть 1.
     */
    @ManyToOne
    @JoinColumn(name = "supply_condition_id", nullable = false)
    @NotNull
    SupplyCondition supplyCondition;

    /**
     * Инкотермс, часть 2.
     */
    @ManyToOne
    @JoinColumn(name = "supply_direction_id", nullable = false)
    @NotNull
    SupplyDirection supplyDirection;

    /**
     * Инкотермс, часть 3.
     */
    @ManyToOne
    @JoinColumn(name = "supply_direction_addition_id")
    SupplyDirection supplyDirectionAddition;
}
