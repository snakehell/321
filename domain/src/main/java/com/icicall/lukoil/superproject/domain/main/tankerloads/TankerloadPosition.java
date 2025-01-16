package com.icicall.lukoil.superproject.domain.main.tankerloads;

import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.BatchSize;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

import static com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition.DEFAULT_BATCH_SIZE;

/**
 * Партии отгрузки.
 */
@Entity
@Table(name = "tankerload_positions")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@BatchSize(size = DEFAULT_BATCH_SIZE)
public class TankerloadPosition {

    static final int DEFAULT_BATCH_SIZE = 5;

    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Плановый номер коносамента.
     */
    @Column(name = "bill_of_lading_plan_number")
    Integer billOfLadingPlanNumber;

    /**
     * Плановая партия.
     */
    @ManyToOne
    @JoinColumn(name = "plan_batch_id")
    PlanBatch planBatch;

    /**
     * Танкерная номинация.
     */
    @ManyToOne
    @JoinColumn(name = "tankerload_id", nullable = false)
    @NotNull
    Tankerload tankerload;

    /**
     * Погрузочная инструкция.
     */
    @OneToOne
    @JoinColumn(name = "loading_instruction_id")
    LoadingInstruction loadingInstruction;

    /**
     * Объем к отгрузке нетто, т.
     */
    @Column(name = "net_volume", nullable = false)
    @NotNull
    BigDecimal netVolume;

    /**
     * Груз (справочник КССС «Продукты»).
     */
    @ManyToOne
    @JoinColumn(name = "material_id", nullable = false)
    @NotNull
    MaterialTechnicalResource material;

    /**
     * Начальная запись.
     */
    @Column(name = "initial", nullable = false)
    boolean initial;

    /**
     * Признак балансовой позиции.
     * Указывает на связь с балансовым МП, которое необходимо отгрузить последним.
     */
    @Column(name = "balance", nullable = false)
    boolean balance;

    /**
     * Сбытовой контракт.
     */
    @ManyToOne
    @JoinColumn(name = "sales_contract_id")
    Contract salesContract;

    /**
     * Статус отгрузки.
     */
    @Column(name = "tankerload_position_shipment_status")
    @Enumerated(EnumType.STRING)
    TankerloadPositionShipmentStatus tankerloadPositionShipmentStatus;

    /**
     * Признак удаления.
     */
    @Column(name = "deleted", nullable = false)
    boolean deleted = false;
}
