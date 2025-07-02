package com.icicall.lukoil.superproject.domain.main.plannedorders;

import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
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
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Настройки отображения столбцов и строк заявки.
 */
@Entity
@Audited
@Getter
@Setter
@Table(name = "planned_order_settings")
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Setting {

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
    @NotNull
    @JoinColumn(name = "product_id", nullable = false)
    MaterialTechnicalResource product;

    /**
     * Заявка.
     */
    @ManyToOne
    @NotNull
    @JoinColumn(name = "planned_order_id", nullable = false)
    PlannedOrder plannedOrder;

    /**
     * Номер сортировки настройки.
     */
    @Column(name = "sort_number")
    Integer sortNumber;

    /**
     * Коллекция производителей, связанных с ПСП.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "setting", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    List<ProducerRouteNode> producerRouteNodes = new ArrayList<>();

    /**
     * Коллекция районов сбыта с уточнением группы, к которой они относятся.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "setting", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    List<SettingSalesPlace> groupedSalesPlaces = new ArrayList<>();

    /**
     * Время последнего изменения задачи (время последнего сохранения в БД).
     */
    @Version
    @Column(name = "last_change_timestamp", nullable = false)
    Instant lastChangeTimestamp;

    public void setProducerRouteNodes(Collection<ProducerRouteNode> producerRouteNodes) {
        this.producerRouteNodes.clear();

        if (producerRouteNodes != null) {
            producerRouteNodes.forEach(i -> i.setSetting(this));
            this.producerRouteNodes.addAll(producerRouteNodes);
        }
    }

    public void setGroupedSalesPlaces(Collection<SettingSalesPlace> groupedSalesPlaces) {
        this.groupedSalesPlaces.clear();

        if (groupedSalesPlaces != null) {
            groupedSalesPlaces.forEach(i -> i.setSetting(this));
            this.groupedSalesPlaces.addAll(groupedSalesPlaces);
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
