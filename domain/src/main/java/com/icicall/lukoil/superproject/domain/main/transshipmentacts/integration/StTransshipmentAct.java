package com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration;

import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation;
import com.icicall.lukoil.superproject.domain.main.utils.AudClass;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Акты слива, отгрузки и перевалки.
 */
@Entity
@Table(name = "st_transshipment_acts")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@AudClass(technical = true, hidden = true)
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class StTransshipmentAct {
    /**
     * Уникальный идентификатор документа.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Номер документа текущей операции.
     */
    @Column(name = "number", nullable = false)
    @NotBlank
    String number;

    /**
     * Дата документа текущей операции.
     */
    @Column(name = "date", nullable = false)
    @NotNull
    LocalDate date;

    /**
     * Тип операции.
     * RECEIPT (прием, код в WS S4HANA - 1)
     * DISPATCH (отгрузка, код в WS S4HANA - 2)
     */
    @Column(name = "operation", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    Operation operation;

    /**
     * Место перевалки (код транспортного узла справочника КССС «Транспортные узлы»).
     */
    @ManyToOne
    @JoinColumn(name = "transshipment_point_id", nullable = false)
    @NotNull
    RouteNode transshipmentPoint;

    /**
     * Место назначения (код транспортного узла справочника КССС «Транспортные узлы»).
     */
    @ManyToOne
    @JoinColumn(name = "destination_point_id")
    RouteNode destinationPoint;

    /**
     * Тип транспорта (код способа транспортировки справочника КССС «Способы транспортировки»).
     */
    @ManyToOne
    @JoinColumn(name = "shipment_condition_id")
    ShipmentCondition shipmentCondition;

    /**
     * Позиции акта.
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER, mappedBy = "transshipmentAct", orphanRemoval = true)
    Set<StTransshipmentActPosition> positions = new HashSet<>();

    /**
     * Дополнительные ЕИ.
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER, mappedBy = "transshipmentAct", orphanRemoval = true)
    Set<StVolumeWeightRecalculationParam> volumeWeightRecalculationParams = new HashSet<>();
}
