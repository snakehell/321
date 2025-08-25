package com.icicall.lukoil.superproject.domain.main.plannedorders;

import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.PrePersist;
import javax.persistence.PreRemove;
import javax.persistence.PreUpdate;
import javax.persistence.Table;
import javax.persistence.Version;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Элементы заявки на планирование.
 */
@Entity
@Table(name = "planned_order_items")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PlannedOrderItem {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Материал (справочник КССС «Продукты»).
     */
    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    @NotNull
    MaterialTechnicalResource product;

    /**
     * Район сбыта (код справочника КССС "Районы сбыта").
     */
    @ManyToOne
    @JoinColumn(name = "sales_place_id")
    SalesPlace salesPlace;

    /**
     * Пункт отправления (справочник КССС «Транспортные узлы»).
     */
    @ManyToOne
    @JoinColumn(name = "departure_point_id")
    RouteNode departurePoint;

    /**
     * Производитель (код справочника КССС «Контрагенты»).
     */
    @ManyToOne
    @JoinColumn(name = "producer_id", nullable = false)
    @NotNull
    Counterparty producer;

    /**
     * Количество, т.
     */
    @Column(name = "amount")
    BigDecimal amount;

    /**
     * Заявка.
     */
    @ManyToOne
    @NotNull
    @JoinColumn(name = "planned_order_id", nullable = false)
    PlannedOrder plannedOrder;

    /**
     * Тип элемента заявки.
     */
    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    ItemType type;

    /**
     * Направление района сбыта (группа, в которую он входит).
     */
    @Column(name = "direction")
    @Enumerated(EnumType.STRING)
    SalesPlaceDirection direction;

    /**
     * Время последнего изменения задачи (время последнего сохранения в БД).
     */
    @Version
    @Column(name = "last_change_timestamp", nullable = false)
    Instant lastChangeTimestamp;

    /**
     * Список масс, разбитый по интервалам периода.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "plannedOrderItem", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    List<PartitionAmount> amounts = new ArrayList<>();

    public void setAmounts(Collection<PartitionAmount> amounts) {
        this.amounts.clear();

        if (amounts != null) {
            amounts.forEach(i -> i.setPlannedOrderItem(this));
            this.amounts.addAll(amounts);
        }
    }

    @PrePersist
    @PreUpdate
    @PreRemove
    public void updateParentLastChangeDate() {
        if (plannedOrder != null) {
            plannedOrder.setLastChangeTimestamp(Instant.now());
        }
    }
}
