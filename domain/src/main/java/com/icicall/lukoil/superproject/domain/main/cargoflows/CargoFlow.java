package com.icicall.lukoil.superproject.domain.main.cargoflows;

import com.icicall.lukoil.superproject.domain.main.businessoperations.BusinessOperation;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.enums.CompoundType;
import com.icicall.lukoil.superproject.domain.main.enums.Market;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Грузопотоки.
 */
@Entity
@Table(name = "cargo_flows")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CargoFlow {

    private static final int DEFAULT_BATCH_SIZE = 5;

    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Производитель (код справочника КССС «Контрагенты»).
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
     * Пункт назначения (справочник КССС «Транспортные узлы»).
     */
    @ManyToOne
    @JoinColumn(name = "destination_point_id")
    RouteNode destinationPoint;

    /**
     * Район сбыта (код справочника КССС "Районы сбыта").
     */
    @ManyToOne
    @JoinColumn(name = "sales_places_id")
    SalesPlace salesPlace;

    /**
     * Условие компаундирования.
     */
    @Column(name = "compounding_condition")
    @Enumerated(EnumType.STRING)
    CompoundType compoundType;

    @Column(name = "market")
    @Enumerated(EnumType.STRING)
    Market market;

    /**
     * Тип груза.
     * OIL (Нефть)
     * GAS_CONDENSATE (Газовый конденсат)
     * OIL_PRODUCT (Нефтепродукт)
     */
    @Column(name = "cargo_type")
    @Enumerated(EnumType.STRING)
    @NotNull
    CargoType cargoType;

    /**
     * Признак активности записи.
     */
    @Column(name = "active", nullable = false)
    boolean active = true;

    /**
     * Хоз.операции, относящиеся к данному грузопотоку.
     */
    @ManyToMany
    @JoinTable(name = "cargo_flows_business_operations",
            joinColumns = @JoinColumn(name = "cargo_flow_id"),
            inverseJoinColumns = @JoinColumn(name = "business_operation_id"))
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<BusinessOperation> businessOperations = new ArrayList<>();

    /**
     * Продукты, относящиеся к данному грузопотоку.
     */
    @ManyToMany
    @JoinTable(name = "cargo_flows_material_technical_resources",
            joinColumns = @JoinColumn(name = "cargo_flow_id"),
            inverseJoinColumns = @JoinColumn(name = "material_id"))
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<MaterialTechnicalResource> products = new ArrayList<>();

    public void setBusinessOperations(List<BusinessOperation> businessOperations) {
        this.businessOperations.clear();
        if (businessOperations == null) {
            return;
        }

        this.businessOperations.addAll(businessOperations);
    }

    public void setProducts(List<MaterialTechnicalResource> products) {
        this.products.clear();
        if (products == null) {
            return;
        }

        this.products.addAll(products);
    }
}
