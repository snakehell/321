package com.icicall.lukoil.superproject.domain.main.plannedorders;

import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.PrePersist;
import javax.persistence.PreRemove;
import javax.persistence.PreUpdate;
import javax.persistence.Table;
import javax.persistence.Version;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

@Entity
@Audited
@Getter
@Setter
@Table(name = "setting_sales_places")
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class SettingSalesPlace {

    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Направление района сбыта (группа, в которую он входит).
     */
    @Column(name = "direction")
    @Enumerated(EnumType.STRING)
    SalesPlaceDirection direction;

    /**
     * Район сбыта (код справочника КССС "Районы сбыта").
     */
    @ManyToOne
    @JoinColumn(name = "sales_place_id")
    @NotNull
    SalesPlace salesPlace;

    /**
     * Производитель - ПСП.
     */
    @ManyToOne
    @JoinColumn(name = "producer_route_node_id")
    ProducerRouteNode producerRouteNode;

    /**
     * Настройки.
     */
    @ManyToOne
    @JoinColumn(name = "setting_id", nullable = false)
    @NotNull
    Setting setting;

    /**
     * Комментарий.
     */
    @ManyToOne
    @JoinColumn(name = "comment_id")
    PlannedOrderComment comment;

    /**
     * Время последнего изменения задачи (время последнего сохранения в БД).
     */
    @Version
    @Column(name = "last_change_timestamp", nullable = false)
    Instant lastChangeTimestamp;

    /**
     * Номер сортировки строки.
     */
    @Column(name = "sort_number")
    Integer sortNumber;

    @PrePersist
    @PreUpdate
    @PreRemove
    public void updateParentLastChangeDate() {
        if (setting != null) {
            setting.setLastChangeTimestamp(Instant.now());
        }
    }
}
