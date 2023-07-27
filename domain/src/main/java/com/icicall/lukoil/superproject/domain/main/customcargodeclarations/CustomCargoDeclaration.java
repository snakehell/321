package com.icicall.lukoil.superproject.domain.main.customcargodeclarations;

import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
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
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Справочник ИСУ Лукойл «Таможенные декларации».
 */
@Entity
@Table(name = "custom_cargo_declarations")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CustomCargoDeclaration {
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Номер таможенной декларации.
     */
    @Column(name = "number")
    String number;

    /**
     * Торговый документ.
     */
    @ManyToOne
    @JoinColumn(name = "contract_id", nullable = false)
    @NotNull
    Contract contract;

    /**
     * Регистрационный номер контракта.
     */
    @Column(name = "contract_reg_number")
    String contractRegNumber;

    /**
     * Код страны/Регион назначения.
     */
    @Column(name = "country_code")
    String countryCode;

    /**
     * Получатель.
     */
    @ManyToOne
    @JoinColumn(name = "recipient_id", nullable = false)
    @NotNull
    Counterparty recipient;

    /**
     * Заказчик.
     */
    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    @NotNull
    Counterparty customer;

    /**
     * Инкотермс, часть 1 (справочник КССС «Условия поставок»).
     */
    @ManyToOne
    @JoinColumn(name = "supply_condition_id", nullable = false)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @NotNull
    SupplyCondition supplyCondition;

    /**
     * Инкотермс, часть 2 (справочник КССС «Направления поставок»).
     */
    @ManyToOne
    @JoinColumn(name = "supply_direction_id", nullable = false)
    @NotNull
    SupplyDirection supplyDirection;

    /**
     * Внешний номер декларации.
     */
    @Column(name = "external_number")
    String externalNumber;

    /**
     * Тип таможенной декларации.
     */
    @ManyToOne
    @JoinColumn(name = "type_id", nullable = false)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @NotNull
    CustomDeclarationType type;

    /**
     * Производитель.
     */
    @ManyToOne
    @JoinColumn(name = "producer_id", nullable = false)
    @NotNull
    Counterparty producer;

    /**
     * Дата рег. ГТД.
     */
    @Column(name = "registration_date", nullable = false)
    @NotNull
    LocalDate registrationDate;

    /**
     * Ссылка на ПВД.
     */
    @ManyToOne
    @JoinColumn(name = "temporary_custom_declaration_id")
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    CustomCargoDeclaration temporaryCustomDeclaration;

    /**
     * Массив позиций таможенных деклараций.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "customCargoDeclaration", orphanRemoval = true)
    List<CustomCargoDeclarationPosition> positions = new ArrayList<>();

    public void setPositions(Collection<CustomCargoDeclarationPosition> positions) {
        this.positions.clear();

        if (positions != null && !positions.isEmpty()) {
            positions.forEach(p -> p.setCustomCargoDeclaration(this));
            this.positions.addAll(positions);
        }
    }
}
