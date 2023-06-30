package com.icicall.lukoil.superproject.domain.main.planbatches;

import com.icicall.lukoil.superproject.domain.main.subsoiltracts.SubsoilTract;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Участки недропользования плановой партии.
 */
@Entity
@Table(name = "plan_batch_subsoil_tract_volumes")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class SubsoilTractVolume {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Плановая партия.
     */
    @ManyToOne
    @JoinColumn(name = "plan_batch_id", nullable = false)
    @NotNull
    PlanBatch planBatch;

    /**
     * Участок недропользования.
     */
    @ManyToOne
    @JoinColumn(name = "subsoil_tract_id", nullable = false)
    @NotNull
    SubsoilTract subsoilTract;

    /**
     * Количество.
     */
    @Column(name = "quantity")
    @NotNull
    BigDecimal value;

    /**
     * Идентификатор единицы измерения (код единицы измерения справочника КССС «Единицы измерения»).
     */
    @ManyToOne
    @JoinColumn(name = "uom_id")
    @NotNull
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    Uom uom;
}
