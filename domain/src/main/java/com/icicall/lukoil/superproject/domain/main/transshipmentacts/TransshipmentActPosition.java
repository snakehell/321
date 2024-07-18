package com.icicall.lukoil.superproject.domain.main.transshipmentacts;

import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.EntityCodeType;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryPosition;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.MapKeyColumn;
import javax.persistence.MapKeyEnumerated;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Позиции актов слива, отгрузки и перевалки.
 */
@Entity
@Table(name = "transshipment_act_positions")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TransshipmentActPosition {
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
    TransshipmentAct transshipmentAct;

    /**
     * Предыдущий акт перевалки.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "previous_act_id")
    TransshipmentAct previousTransshipmentAct;

    /**
     * Первичная отгрузка.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id")
    Shipment shipment;

    /**
     * Номер контейнера.
     */
    //TODO: move to shipment entity
    @Column(name = "container_number")
    String containerNumber;

    /**
     * Плановая партия.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_batch_id")
    PlanBatch planBatch;

    /**
     * Позиция танкерной номинации.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tankerload_position_id")
    TankerloadPosition tankerloadPosition;

    /**
     * Индикатор переадресации.
     */
    @Column(name = "route_change_indicator")
    Boolean routeChangeIndicator;

    /**
     * Объем по позиции акта в единицах измерения.
     */
    @Embedded
    Amount amount;

    /**
     * Позиция инвентаризации (Излишек).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_position_id")
    InventoryPosition inventoryPositionSurplus;

    /**
     * Номер грузовой таможенной декларации.
     */
    @Column(name = "customs_cargo_declaration")
    String customsCargoDeclaration;

    /**
     * Объемы по позиции акта в доп. единицах измерения.
     */
    @ElementCollection
    @CollectionTable(name = "transshipment_act_position_amounts",
            joinColumns = @JoinColumn(name = "position_id"))
    @Fetch(value = FetchMode.SUBSELECT)
    Set<Amount> additionalAmounts = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "transshipment_act_position_codes", joinColumns = @JoinColumn(name = "position_id"))
    @MapKeyColumn(name = "type")
    @MapKeyEnumerated(EnumType.STRING)
    @Column(name = "value", nullable = false)
    Map<EntityCodeType, String> externalCodes = new HashMap<>();

    /**
     * Признак удаления.
     */
    @Column(name = "deleted", nullable = false)
    boolean deleted;

    /**
     * Признак основной позиции.
     * Используется при расчете баррелей для Нефти.
     */
    @Column(name = "primary_position", nullable = false)
    boolean primaryPosition = false;

    public String getExternalCode(EntityCodeType entityCodeType) {
        return externalCodes.get(entityCodeType);
    }

    public void setExternalCode(EntityCodeType entityCodeType, String value) {
        externalCodes.put(entityCodeType, value);
    }
}
