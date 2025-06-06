package com.icicall.lukoil.superproject.domain.main.tankerloads;

import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.domain.main.enums.VettingInspectionStatus;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import com.icicall.lukoil.superproject.domain.main.unloadpoints.UnloadPoint;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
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
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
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

    private static final int DEFAULT_BATCH_SIZE = 5;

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
     * Пункт разгрузки.
     */
    @ManyToOne
    @JoinColumn(name = "unload_point_id")
    UnloadPoint unloadPoint;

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
     * Дата подхода.
     */
    @Column(name = "approach_date")
    LocalDate approachDate;

    /**
     * Дата погрузки.
     */
    @Column(name = "shipping_date")
    LocalDate shippingDate;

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
            joinColumns = @JoinColumn(name = "planned_gross_loading_volume_uom_id"))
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
     * Флаг танкера.
     */
    @Column(name = "tanker_flag")
    String tankerFlag;

    /**
     * Признак удаления.
     */
    @Column(name = "deleted", nullable = false)
    boolean deleted;

    /**
     * Партия с.
     */
    @Column(name = "plan_batch_since", nullable = false, columnDefinition = "date")
    @NotNull
    YearMonth planBatchSince;

    /**
     * Партия по.
     */
    @Column(name = "plan_batch_till", nullable = false, columnDefinition = "date")
    @NotNull
    YearMonth planBatchTill;

    /**
     * Инспектор.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "surveyor_id")
    Counterparty surveyor;

    /**
     * Признак переходящей номинации.
     */
    @Column(name = "transferring", nullable = false)
    boolean transferring;

    @Column(name = "readiness_status", nullable = false)
    @Enumerated(EnumType.STRING)
    ReadinessStatus readinessStatus = ReadinessStatus.DRAFT;

    /**
     * Статус веттинг инспекции.
     */
    @Column(name = "vetting_inspection_status")
    @Enumerated(EnumType.STRING)
    VettingInspectionStatus vettingInspectionStatus;

    /**
     * Список связанных партий отгрузок.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "tankerload", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<TankerloadPosition> tankerloadPositions = new ArrayList<>();

    /**
     * Список погрузочных инструкций.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "tankerload", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<LoadingInstruction> loadingInstructions = new ArrayList<>();

    /**
     * Список примечаний.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "tankerload", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<TankerloadComment> tankerloadComments = new ArrayList<>();

    /**
     * Количество оригиналов сертификата происхождения (для танкерных номинаций с типом груза = нефтепродукты).
     */
    @Column(name = "original_certificates_number")
    Integer originalCertificatesNumber;

    /**
     * Условие отгрузки (справочника КССС «Условия отгрузки»).
     */
    @ManyToOne
    @JoinColumn(name = "shipment_condition_id", nullable = false)
    @NotNull
    ShipmentCondition shipmentCondition;

    public void setTankerloadComments(Collection<TankerloadComment> notes) {
        this.tankerloadComments.clear();

        if (notes != null) {
            notes.forEach(p -> p.setTankerload(this));
            this.tankerloadComments.addAll(notes);
        }
    }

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
