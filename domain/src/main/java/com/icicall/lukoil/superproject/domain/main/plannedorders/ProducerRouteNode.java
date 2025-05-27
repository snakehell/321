package com.icicall.lukoil.superproject.domain.main.plannedorders;

import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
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
import javax.persistence.PrePersist;
import javax.persistence.PreRemove;
import javax.persistence.PreUpdate;
import javax.persistence.Table;
import javax.persistence.Version;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

/**
 * Таблица связи производителя и ПСП.
 */
@Entity
@Audited
@Getter
@Setter
@Table(name = "producers_route_nodes")
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ProducerRouteNode {

    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Номер сортировки строки.
     */
    @NotNull
    @Column(name = "sort_number", nullable = false)
    Integer sortNumber;

    /**
     * Производитель (справочник КССС «Контрагенты»).
     */
    @ManyToOne
    @JoinColumn(name = "producer_id", nullable = false)
    @NotNull
    Counterparty producer;

    /**
     * Пункт отправления (справочник КССС «Транспортные узлы»).
     */
    @ManyToOne
    @JoinColumn(name = "departure_point_id", nullable = false)
    @NotNull
    RouteNode departurePoint;

    /**
     * Настройки.
     */
    @ManyToOne
    @JoinColumn(name = "setting_id")
    @NotNull
    Setting setting;

    /**
     * Признак того, что остатки на конец периода должны быть равны 0.
     */
    @Column(name = "remains_equal_zero", nullable = false)
    boolean endOfThePeriodRemainsEqualZero = false;

    /**
     * Время последнего изменения задачи (время последнего сохранения в БД).
     */
    @Version
    @Column(name = "last_change_timestamp", nullable = false)
    Instant lastChangeTimestamp;

    @PrePersist
    @PreUpdate
    @PreRemove
    public void updateParentLastChangeDate() {
        if (setting != null) {
            setting.setLastChangeTimestamp(Instant.now());
        }
    }
}
