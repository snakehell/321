package com.icicall.lukoil.superproject.domain.main.tankers;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Запись с названием танкера.
 */
@Entity
@Table(name = "tanker_names")
@Getter
@Setter
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TankerName {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Танкер.
     */
    @ManyToOne
    @JoinColumn(name = "tanker_id", nullable = false)
    @NotNull
    Tanker tanker;

    /**
     * Наименование танкера на английском.
     */
    @Column(name = "english_name", nullable = false)
    @NotBlank
    String englishName;

    /**
     * Наименование танкера на русском.
     */
    @Column(name = "name", nullable = false)
    @NotBlank
    String name;

    /**
     * Дата начала действия наименования танкера.
     */
    @Column(name = "since_date", nullable = false)
    @NotNull
    LocalDate sinceDate;

    /**
     * Дата окончания действия наименования танкера.
     */
    @Column(name = "till_date")
    LocalDate tillDate;
}
