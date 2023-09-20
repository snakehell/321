package com.icicall.lukoil.superproject.domain.main.tankerloads;

import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.AssociationOverride;
import javax.persistence.AttributeOverride;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Танкерные партии.
 */
@Entity
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Table(name = "tankerloads")
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Tankerload {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Тип груза.
     */
    @Column(name = "cargo_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    CargoType cargoType;

    /**
     * Порт отправления (справочник КССС «Транспортные узлы»).
     */
    @ManyToOne
    @JoinColumn(name = "departure_point_id", nullable = false)
    @NotNull
    RouteNode departurePoint;

    /**
     * Порт назначения (справочник КССС «Транспортные узлы»).
     */
    @ManyToOne
    @JoinColumn(name = "destination_point_id")
    RouteNode destinationPoint;

    /**
     * Дата начала погрузки.
     */
    @Column(name = "shipping_date_since")
    LocalDate shippingDateSince;

    /**
     * Дата окончания погрузки.
     */
    @Column(name = "shipping_date_till")
    LocalDate shippingDateTill;

    /**
     * Покупатель (код справочника КССС «Контрагенты»).
     */
    @ManyToOne
    @JoinColumn(name = "customer_id")
    Counterparty customer;

    /**
     * Танкер (справочник «Танкеры»).
     */
    @ManyToOne
    @JoinColumn(name = "tanker_id")
    Tanker tanker;

    /**
     * Плановый объем погрузки брутто, т.
     */
    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "planned_gross_loading_volume"))
    @AssociationOverride(name = "uom",
            joinColumns = @JoinColumn(name = "planned_gross_loading_volume_uom_id", nullable = false))
    Amount plannedGrossLoadingVolume;

    /**
     * Плановый объем погрузки нетто, т.
     */
    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "planned_net_loading_volume"))
    @AssociationOverride(name = "uom",
            joinColumns = @JoinColumn(name = "planned_net_loading_volume_uom_id"))
    Amount plannedNetLoadingVolume;

    /**
     * Позиция (очередность погрузки в порту).
     */
    @Column(name = "loading_order_position")
    String loadingOrderPosition;

    /**
     * Причал.
     */
    @Column(name = "berth")
    String berth;

    /**
     * Погрузочная инструкция.
     */
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "loading_instruction_id")
    private LoadingInstruction loadingInstruction;

    /**
     * Список связанных партий отгрузок.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "tankerload", orphanRemoval = true)
    List<TankerloadPosition> tankerloadPositions = new ArrayList<>();

    /**
     * Список погрузочных инструкций.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "tankerload", orphanRemoval = true)
    List<LoadingInstruction> loadingInstructions = new ArrayList<>();

    public void setLoadingInstructions(List<LoadingInstruction> instructions) {
        this.loadingInstructions.clear();

        if (instructions != null) {
            instructions.forEach(p -> p.setTankerload(this));
            this.loadingInstructions.addAll(instructions);
        }
    }

    public void setTankerloadPositions(List<TankerloadPosition> positions) {
        this.tankerloadPositions.clear();

        if (positions != null) {
            positions.forEach(p -> p.setTankerload(this));
            this.tankerloadPositions.addAll(positions);
        }
    }
}
