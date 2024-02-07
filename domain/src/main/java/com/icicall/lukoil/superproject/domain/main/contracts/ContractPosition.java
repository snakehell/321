package com.icicall.lukoil.superproject.domain.main.contracts;

import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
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

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Позиция контракта (Справочник ИСУ Лукойл «Контракты»).
 */
@Entity
@Table(name = "contract_positions")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ContractPosition {

    private static final int DEFAULT_BATCH_SIZE = 20;

    @Id
    @Column(columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Торговый документ.
     */
    @ManyToOne
    @JoinColumn(name = "contract_id", nullable = false)
    @NotNull
    Contract contract;

    /**
     * Позиция торгового документа.
     */
    @Column(name = "position_number", nullable = false)
    int positionNumber;

    /**
     * Продукт (справочник КССС "ТМЦ и услуги").
     */
    @ManyToOne
    @JoinColumn(name = "material_id")
    MaterialTechnicalResource material;

    /**
     * Договорное количество в ПЕ.
     */
    @Column(name = "quantity")
    BigDecimal quantity;

    /**
     * Продажная ЕИ.
     */
    @ManyToOne
    @JoinColumn(name = "uom_id", nullable = false)
    @NotNull
    Uom uom;

    /**
     * Признак удаления (X - удалено, пусто - не удалено).
     */
    @Column(name = "deleted", nullable = false)
    boolean deleted = false;

    /**
     * Перечень условий инкотермс для позиции.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "contractPosition", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<IncotermsItem> incotermsItems = new ArrayList<>();

    public void setIncotermsItems(Collection<IncotermsItem> incotermsItems) {
        this.incotermsItems.clear();

        if (incotermsItems != null && !incotermsItems.isEmpty()) {
            incotermsItems.forEach(i -> i.setContractPosition(this));
            this.incotermsItems.addAll(incotermsItems);
        }
    }
}
