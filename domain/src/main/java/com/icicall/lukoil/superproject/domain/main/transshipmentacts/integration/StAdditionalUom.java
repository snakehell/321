package com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration;

import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import com.icicall.lukoil.superproject.domain.main.utils.AudClass;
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
 * Дополнительные единицы измерения для позиций актов слива, отгрузки и перевалки.
 */
@Entity
@Table(name = "st_transshipment_act_position_add_uoms")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@AudClass(technical = true, hidden = true)
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class StAdditionalUom {
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    @ManyToOne
    @JoinColumn(name = "act_position_id", nullable = false)
    StTransshipmentActPosition actPosition;

    /**
     * Количество.
     */
    @Column(name = "quantity", nullable = false)
    @NotNull
    BigDecimal quantity;

    /**
     * Идентификатор дополнительной единицы измерения (код единицы измерения справочника КССС «Единицы измерения»).
     */
    @ManyToOne
    @JoinColumn(name = "uom_id", nullable = false)
    @NotNull
    Uom uom;
}
