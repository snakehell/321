package com.icicall.lukoil.superproject.domain.main.customcargodeclarations;

import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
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
 * Подпозиция таможенной декларации (Справочник ИСУ Лукойл «Таможенные декларации»).
 */
@Entity
@Table(name = "custom_cargo_declaration_sub_positions")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CustomCargoDeclarationSubPosition {
    @Id
    @Column(columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    @ManyToOne
    @JoinColumn(name = "position_id", nullable = false)
    @NotNull
    CustomCargoDeclarationPosition customCargoDeclarationPosition;

    /**
     * Документ на стороне СУПер.
     */
    @ManyToOne
    @JoinColumn(name = "act_id", nullable = false)
    @NotNull
    TransshipmentAct act;

    /**
     * Количество.
     */
    @Column(name = "quantity", precision = 13, scale = 3, nullable = false)
    @NotNull
    BigDecimal quantity;

    /**
     * Единица измерения.
     */
    @ManyToOne
    @JoinColumn(name = "uom_id", nullable = false)
    @NotNull
    Uom uom;
}
