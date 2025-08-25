package com.icicall.lukoil.superproject.domain.main.plannedorders;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;

/**
 * Элемент с массой конкретного интервала периода планирования.
 */
@Entity
@Audited
@Getter
@Setter
@Table(name = "partition_amounts")
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PartitionAmount {

    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Дата начала интервала в периоде.
     */
    @NotNull
    @Column(name = "partition_start", columnDefinition = "date", nullable = false)
    YearMonth partitionStart;

    /**
     * Количество, т. (в соответствующем интервале периода).
     */
    @Column(name = "amount")
    BigDecimal amount;

    /**
     * Элемент заявки.
     */
    @ManyToOne
    @NotNull
    @JoinColumn(name = "planned_order_item_id", nullable = false)
    PlannedOrderItem plannedOrderItem;
}
