package com.icicall.lukoil.superproject.domain.main.responsiblepersons.authorities;

import com.icicall.lukoil.superproject.domain.main.enums.PrintedFormAuthority;
import com.icicall.lukoil.superproject.domain.main.responsiblepersons.ResponsiblePerson;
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
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Полномочия ответственного лица.
 */
@Entity
@Audited
@Getter
@Setter
@NoArgsConstructor
@Table(name = "authorities")
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Authority {

    private static final int DEFAULT_BATCH_SIZE = 5;

    /**
     * ID.
     */
    @Id
    @EqualsAndHashCode.Include
    @Column(columnDefinition = "uuid", nullable = false)
    final UUID id = UUID.randomUUID();

    /**
     * Полномочие в печатной форме.
     */
    @Column(name = "printed_form_authority", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotBlank
    PrintedFormAuthority printedFormAuthority;

    /**
     * По умолчанию.
     */
    @Column(name = "by_default", nullable = false)
    boolean byDefault;

    /**
     * Ответственное лицо.
     */
    @ManyToOne
    @JoinColumn(name = "responsible_person_id", nullable = false)
    @NotNull
    ResponsiblePerson responsiblePerson;

    /**
     * Документы, подтверждающие полномочия.
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER, mappedBy = "authority", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    Set<AuthorityDocument> documents = new HashSet<>();

    public void setDocuments(Collection<AuthorityDocument> documents) {
        this.documents.clear();

        if (documents != null) {
            documents.forEach(p -> p.setAuthority(this));
            this.documents.addAll(documents);
        }
    }
}
