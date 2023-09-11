package com.icicall.lukoil.superproject.domain.main.transporthubs;

import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Транспортные узлы по видам транспорта, входящие в состав перевалочного узла.
 */
@Entity
@Table(name = "transport_hub_units")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TransportHubUnit {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Перевалочный узел.
     */
    @ManyToOne
    @JoinColumn(name = "transport_hub_id", nullable = false)
    @NotNull
    TransportHub transportHub;

    /**
     * Тип груза.
     */
    @Column(name = "cargo_type")
    @Enumerated(EnumType.STRING)
    CargoType cargoType;

    /**
     * Транспортный узел (Справочник КССС "Транспортные узлы").
     */
    @ManyToOne
    @JoinColumn(name = "route_node_id", nullable = false)
    @NotNull
    RouteNode routeNode;

    /**
     * Условие отгрузки (Справочник КССС "Условия отгрузки").
     */
    @ManyToOne
    @JoinColumn(name = "shipment_condition_id", nullable = false)
    @NotNull
    ShipmentCondition shipmentCondition;
}
