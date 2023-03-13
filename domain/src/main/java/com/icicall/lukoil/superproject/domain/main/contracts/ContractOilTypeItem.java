package com.icicall.lukoil.superproject.domain.main.contracts;

import com.icicall.lukoil.superproject.domain.main.oiltypes.OilType;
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
import java.util.UUID;

/**
 * Сорта нефти для позиций контракта (Справочник ИСУ Лукойл «Контракты»).
 */
@Entity
@Table(name = "contract_oil_types")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ContractOilTypeItem {
    /**
     * ID.
     */
    @Id
    @Column(columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    final UUID id = UUID.randomUUID();

    /**
     * Торговый документ.
     */
    @ManyToOne
    @JoinColumn(name = "contract_id", nullable = false)
    @NotNull
    Contract contract;

    /**
     * Сорт нефти (Справочник КССС "Сорта нефти").
     */
    @ManyToOne
    @JoinColumn(name = "oil_type_id", nullable = false)
    @NotNull
    OilType oilType;
}
