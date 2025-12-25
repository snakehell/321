package com.icicall.lukoil.superproject.domain.main.customcargodeclarations;

import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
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
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Позиция таможенной декларации (Справочник ИСУ Лукойл «Таможенные декларации»).
 */
@Entity
@Table(name = "custom_cargo_declaration_positions")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CustomCargoDeclarationPosition {
    @Id
    @Column(columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    @ManyToOne
    @JoinColumn(name = "custom_cargo_declaration_id", nullable = false)
    @NotNull
    CustomCargoDeclaration customCargoDeclaration;

    /**
     * Позиция таможенной декларации.
     */
    @Column(name = "position_number", nullable = false)
    @NotNull
    Integer positionNumber;

    /**
     * Количество.
     */
    @Column(name = "quantity", precision = 19, scale = 3, nullable = false)
    @NotNull
    BigDecimal quantity;

    /**
     * Единица измерения.
     */
    @ManyToOne
    @JoinColumn(name = "uom_id", nullable = false)
    @NotNull
    Uom uom;

    /**
     * Статистический номер товара (ТНВЭД).
     */
    @Column(name = "statistical_item_number", nullable = false)
    @NotBlank
    String statisticalItemNumber;

    /**
     * Описание.
     */
    @Column(name = "description", nullable = false)
    @NotBlank
    String description;

    /**
     * Вес брутто.
     */
    @Column(name = "gross_weight", nullable = false)
    @NotNull
    BigDecimal grossWeight;

    /**
     * Вес нетто.
     */
    @Column(name = "net_weight", nullable = false)
    @NotNull
    BigDecimal netWeight;

    /**
     * Ссылка на ПВД.
     */
    @ManyToOne
    @JoinColumn(name = "temporary_custom_declaration_id")
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    CustomCargoDeclaration temporaryCustomDeclaration;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "customCargoDeclarationPosition", orphanRemoval = true)
    List<CustomCargoDeclarationSubPosition> subPositions = new ArrayList<>();

    public void setSubPositions(Collection<CustomCargoDeclarationSubPosition> subPositions) {
        this.subPositions.clear();

        if (subPositions != null) {
            subPositions.forEach(p -> p.setCustomCargoDeclarationPosition(this));
            this.subPositions.addAll(subPositions);
        }
    }
}
