package com.icicall.lukoil.superproject.domain.main.tankerloads;

import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.enums.LoadType;
import com.icicall.lukoil.superproject.domain.main.freightconditions.FreightCondition;
import com.icicall.lukoil.superproject.domain.main.oiltypes.OilType;
import com.icicall.lukoil.superproject.domain.main.responsiblepersons.ResponsiblePerson;
import com.icicall.lukoil.superproject.domain.main.signingconditions.SigningCondition;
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
import javax.persistence.FetchType;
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Погрузочная инструкция.
 */
@Entity
@Table(name = "loading_instructions")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class LoadingInstruction {

    private static final int DEFAULT_BATCH_SIZE = 20;
    private static final int DEFAULT_UNLOAD_POINTS_BATCH_SIZE = 5;

    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id;

    /**
     * Номер погрузочной инструкции.
     */
    @Column(name = "number", nullable = false)
    @NotBlank
    String number;

    /**
     * Дата создания инструкции.
     */
    @Column(name = "creation_date", nullable = false)
    @NotNull
    LocalDate creationDate;

    /**
     * Дата чартера.
     */
    @Column(name = "charter_party_date")
    LocalDate charterPartyDate;

    /**
     * Сорт нефти.
     */
    @ManyToOne
    @JoinColumn(name = "oil_type_id")
    OilType oilType;

    /**
     * Танкерная номинация.
     */
    @ManyToOne
    @JoinColumn(name = "tankerload_id", nullable = false)
    @NotNull
    Tankerload tankerload;

    /**
     * Покупатель.
     */
    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    @NotNull
    Counterparty customer;

    /**
     * Адресат.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "addressee_id", nullable = false)
    @NotNull
    ResponsiblePerson addressee;

    /**
     * Способ загрузки танкера.
     */
    @Column(name = "load_type")
    @Enumerated(EnumType.STRING)
    LoadType loadType;

    /**
     * Исполнитель.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "executive_id", nullable = false)
    @NotNull
    ResponsiblePerson executive;

    /**
     * Тип принятия груза.
     */
    @ManyToOne
    @JoinColumn(name = "cargo_acceptance_type_id")
    CargoAcceptanceType cargoAcceptanceType;

    /**
     * Грузополучатель.
     */
    @Column(name = "consignee")
    String consignee;

    /**
     * Уведомляемая сторона.
     */
    @ManyToOne
    @JoinColumn(name = "notify_party_id")
    NotifyParty notifyParty;

    /**
     * Условия фрахта.
     */
    @ManyToOne
    @JoinColumn(name = "freight_condition_id")
    FreightCondition freightCondition;

    /**
     * Условия подписания.
     */
    @ManyToOne
    @JoinColumn(name = "signing_condition_id")
    SigningCondition signingCondition;

    /**
     * Документы инструкции.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "loadingInstruction", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<LoadingInstructionDocument> documents = new ArrayList<>();

    /**
     * Пункты разгрузки.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "loadingInstruction", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_UNLOAD_POINTS_BATCH_SIZE)
    Set<LoadingInstructionUnloadPoint> unloadPoints = new HashSet<>();

    /**
     * Требования покупателя.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "loadingInstruction", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    Set<LoadingInstructionBuyerRequirement> buyerRequirements = new HashSet<>();

    public void setDocuments(Collection<LoadingInstructionDocument> documents) {
        this.documents.clear();

        if (documents != null && !documents.isEmpty()) {
            documents.forEach(i -> i.setLoadingInstruction(this));
            this.documents.addAll(documents);
        }
    }

    public void setUnloadPoints(Collection<LoadingInstructionUnloadPoint> loadingInstructionUnloadPoints) {
        this.unloadPoints.clear();

        if (loadingInstructionUnloadPoints != null) {
            loadingInstructionUnloadPoints.forEach(p -> p.setLoadingInstruction(this));
            this.unloadPoints.addAll(loadingInstructionUnloadPoints);
        }
    }

    public void setBuyerRequirements(Collection<LoadingInstructionBuyerRequirement> buyerRequirements) {
        this.buyerRequirements.clear();

        if (buyerRequirements != null) {
            buyerRequirements.forEach(p -> p.setLoadingInstruction(this));
            this.buyerRequirements.addAll(buyerRequirements);
        }
    }
}
