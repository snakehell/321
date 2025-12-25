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
import javax.validation.constraints.NotBlank;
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
    @Column(name = "number", nullable = false)
    @NotBlank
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
    @Column(name = "contract_reg_number", nullable = false)
    @NotBlank
    String contractRegNumber;

    /**
     * Код страны/Регион назначения.
     */
    @Column(name = "country_code", nullable = false)
    @NotBlank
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
    @JoinColumn(name = "supply_direction_id")
    SupplyDirection supplyDirection;

    /**
     * Инкотермс, часть 2 Текст.
     */
    @Column(name = "supply_direction_text")
    String supplyDirectionText;

    /**
     * Внешний номер декларации.
     */
    @Column(name = "external_number", nullable = false)
    @NotBlank
    String externalNumber;

    /**
     * Тип таможенной декларации.
     */
    @ManyToOne
    @JoinColumn(name = "type_id", nullable = false)
    @NotNull
    CustomDeclarationType type;

    /**
     * Отправитель.
     */
    @ManyToOne
    @JoinColumn(name = "consignor_id", nullable = false)
    @NotNull
    Counterparty consignor;

    /**
     * Дата рег. ГТД.
     */
    @Column(name = "registration_date", nullable = false)
    @NotNull
    LocalDate registrationDate;

    /**
     * Номер комиссионного контракта.
     */
    @ManyToOne
    @JoinColumn(name = "commission_contract_id")
    Contract commissionContract;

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
