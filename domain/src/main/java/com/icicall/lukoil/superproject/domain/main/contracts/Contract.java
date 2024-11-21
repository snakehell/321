package com.icicall.lukoil.superproject.domain.main.contracts;

import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.oiltypes.OilType;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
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
 * Контракты (Справочник ИСУ Лукойл "Контракты").
 */
@Entity
@Table(name = "contracts")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Contract {

    private static final int DEFAULT_BATCH_SIZE = 20;

    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    UUID id = UUID.randomUUID();

    /**
     * Торговый документ.
     */
    @Column(name = "code", nullable = false, unique = true)
    @NotBlank
    @EqualsAndHashCode.Include
    String code;

    /**
     * Тип контракта.
     */
    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    ContractType type;

    /**
     * Дата создания записи.
     */
    @Column(name = "creation_date", nullable = false)
    @NotNull
    LocalDate creationDate;

    /**
     * Имя исполнителя, создавшего объект.
     */
    @Column(name = "username", nullable = false)
    @NotBlank
    String userName;

    /**
     * Вид торгового документа.
     */
    @Column(name = "trade_document_type")
    @Enumerated(EnumType.STRING)
    TradeDocumentType tradeDocumentType;

    /**
     * Дата начала действия.
     */
    @Column(name = "start_date")
    LocalDate startDate;

    /**
     * Дата окончания действия.
     */
    @Column(name = "end_date")
    LocalDate endDate;

    /**
     * Сбытовая организация.
     * Обязательно к заполнению для SD/SO.
     */
    @Column(name = "sales_organization")
    String salesOrganization;

    /**
     * Канал сбыта.
     * Обязательно к заполнению для SD/SO.
     */
    @Column(name = "distribution_channel")
    @Enumerated(EnumType.STRING)
    DistributionChannel distributionChannel;

    /**
     * Сектор.
     * Обязательно к заполнению для SD/SO.
     */
    @Column(name = "division")
    @Enumerated(EnumType.STRING)
    Division division;

    /**
     * Контрагент.
     */
    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    @NotNull
    Counterparty customer;

    /**
     * Реестровый номер договора.
     */
    @Column(name = "registry_number", nullable = false)
    @NotBlank
    String registryNumber;

    /**
     * Полный номер договора.
     */
    @Column(name = "full_number", nullable = false)
    @NotBlank
    String fullNumber;

    /**
     * Номер доп соглашения.
     */
    @Column(name = "additional_agreement_number")
    String additionalAgreementNumber;

    /**
     * Тип таблицы пересчета в баррели (Группа клиентов 4).
     */
    @Column(name = "quantity_conversion_table")
    String quantityConversionTable;

    /**
     * Полный номер вышестоящего договора.
     */
    @Column(name = "parent_contract_number")
    String parentContractNumber;

    @ManyToMany
    @JoinTable(name = "contracts_oil_types",
            joinColumns = @JoinColumn(name = "contract_id"),
            inverseJoinColumns = @JoinColumn(name = "oil_type_id"))
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<OilType> oilTypes = new ArrayList<>();

    /**
     * Массив позиций договоров.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "contract", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<ContractPosition> positions = new ArrayList<>();

    public void setPositions(Collection<ContractPosition> positions) {
        this.positions.clear();

        if (positions != null) {
            positions.forEach(p -> p.setContract(this));
            this.positions.addAll(positions);
        }
    }

    public void setOilTypes(Collection<OilType> oilTypes) {
        this.oilTypes.clear();
        if (oilTypes != null) {
            this.oilTypes.addAll(oilTypes);
        }
    }
}
