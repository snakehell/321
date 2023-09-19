package com.icicall.lukoil.superproject.domain.main.transshipmentacts;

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
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Параметры объемно-массового пересчета для актов слива, отгрузки и перевалки.
 */
@Entity
@Table(name = "transshipment_act_volume_weight_recalc_params")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class VolumeWeightRecalculationParam {
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    @ManyToOne
    @JoinColumn(name = "act_id", nullable = false)
    TransshipmentAct transshipmentAct;

    /**
     * Идентификатор параметра.
     */
    @Column(name = "code", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    OilQualityIndicator qualityIndicator;

    /**
     * Значение параметра (строковое).
     */
    @Column(name = "string_value")
    String stringValue;

    /**
     * Значение параметра.
     */
    @Column(name = "value")
    BigDecimal value;

    /**
     * Единица измерения значения параметра (код единицы измерения справочника КССС «Единицы измерения»).
     */
    @ManyToOne
    @JoinColumn(name = "uom_id")
    Uom uom;
}
