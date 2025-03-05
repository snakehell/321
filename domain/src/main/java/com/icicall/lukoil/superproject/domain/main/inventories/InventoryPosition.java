package com.icicall.lukoil.superproject.domain.main.inventories;

import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.AttributeOverride;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static com.icicall.lukoil.superproject.domain.main.inventories.InventoryPosition.DEFAULT_BATCH_SIZE;

/**
 * Позиции актов инвентаризации.
 */
@Entity
@Table(name = "inventory_positions")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@BatchSize(size = DEFAULT_BATCH_SIZE)
public class InventoryPosition {

    static final int DEFAULT_BATCH_SIZE = 5;

    /**
     * Уникальный идентификатор позиции акта.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Внешний код.
     */
    @Column(name = "external_code")
    String externalCode;

    @ManyToOne
    @JoinColumn(name = "inventory_id", nullable = false)
    @NotNull
    Inventory inventory;

    /**
     * Номер позиции.
     */
    @Column(name = "number", nullable = false)
    @NotBlank
    String number;

    /**
     * Материал (справочник КССС «Продукты»).
     */
    @ManyToOne
    @JoinColumn(name = "material_id", nullable = false)
    @NotNull
    MaterialTechnicalResource material;

    /**
     * Контрагент завода, КССС.
     */
    @ManyToOne
    @JoinColumn(name = "refinery_id", nullable = false)
    @NotNull
    Counterparty refinery;

    /**
     * Сбытовой контракт.
     */
    @ManyToOne
    @JoinColumn(name = "sales_contract_id", nullable = false)
    @NotNull
    Contract salesContract;

    /**
     * Количество, т.
     */
    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "quantity"))
    Amount amount;

    /**
     * Признак недостачи.
     * true – недостача, false – излишек.
     */
    @Column(name = "shortage_indicator", nullable = false)
    boolean shortage;

    /**
     * Владелец ресурса, КССС.
     */
    @ManyToOne
    @JoinColumn(name = "resource_owner_id", nullable = false)
    @NotNull
    Counterparty resourceOwner;

    /**
     * Первичная отгрузка.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id")
    Shipment shipment;

    /**
     * Признак удаления.
     */
    @Column(name = "deleted", nullable = false)
    boolean deleted;

    /**
     * Списания недостачи.
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER, mappedBy = "inventoryPosition", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    Set<ShortageAllocation> shortageAllocations = new HashSet<>();

    public void setShortageAllocations(Set<ShortageAllocation> shortageAllocations) {
        this.shortageAllocations.clear();

        if (shortageAllocations != null) {
            shortageAllocations.forEach(p -> p.setInventoryPosition(this));
            this.shortageAllocations.addAll(shortageAllocations);
        }
    }
}
