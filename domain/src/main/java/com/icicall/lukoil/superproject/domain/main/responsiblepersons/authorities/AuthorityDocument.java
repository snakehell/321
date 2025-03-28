package com.icicall.lukoil.superproject.domain.main.responsiblepersons.authorities;

import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.enums.DocumentType;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Документы, подтверждающие полномочия.
 */

@Entity
@Audited
@Getter
@Setter
@NoArgsConstructor
@Table(name = "authority_documents")
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class AuthorityDocument {

    private static final int DEFAULT_BATCH_SIZE = 5;

    /**
     * ID.
     */
    @Id
    @EqualsAndHashCode.Include
    @Column(columnDefinition = "uuid", nullable = false)
    final UUID id = UUID.randomUUID();

    /**
     * Тип документа.
     */
    @Column(name = "document_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotBlank
    DocumentType documentType;

    /**
     * Номер документа.
     */
    @Column(name = "number", nullable = false)
    @NotBlank
    String number;

    /**
     * Дата начала.
     */
    @Column(name = "since_date")
    LocalDate sinceDate;

    /**
     * Дата окончания.
     */
    @Column(name = "till_date")
    LocalDate tillDate;

    /**
     * Полномочие.
     */
    @ManyToOne
    @JoinColumn(name = "authority_id", nullable = false)
    @NotNull
    Authority authority;

    /**
     * HГДО, НПЗ.
     */
    @ManyToMany
    @JoinTable(name = "authority_documents_counterparties",
            joinColumns = @JoinColumn(name = "authority_document_id"),
            inverseJoinColumns = @JoinColumn(name = "counterparty_id"))
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<Counterparty> counterparties = new ArrayList<>();

    public void setCounterparties(List<Counterparty> counterparties) {
        this.counterparties.clear();
        if (counterparties == null) {
            return;
        }

        this.counterparties.addAll(counterparties);
    }
}
