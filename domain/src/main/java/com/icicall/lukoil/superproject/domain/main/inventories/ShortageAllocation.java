package com.icicall.lukoil.superproject.domain.main.inventories;

import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.BatchSize;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

import static com.icicall.lukoil.superproject.domain.main.inventories.ShortageAllocation.DEFAULT_BATCH_SIZE;

/**
 * Списания недостачи.
 */
@Entity
@Table(name = "shortage_allocations")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@BatchSize(size = DEFAULT_BATCH_SIZE)
public class ShortageAllocation {

    static final int DEFAULT_BATCH_SIZE = 5;

    /**
     * Уникальный идентификатор списания недостачи.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Позиция недостачи.
     */
    @ManyToOne
    @JoinColumn(name = "inventory_position_id", nullable = false)
    @NotNull
    InventoryPosition inventoryPosition;

    /**
     * Позиция акта.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transshipment_act_position_id", nullable = false)
    @NotNull
    TransshipmentActPosition transshipmentActPosition;

    /**
     * Объем списания недостачи, т.
     */
    @Column(name = "value", nullable = false)
    @NotNull
    BigDecimal value;
}
