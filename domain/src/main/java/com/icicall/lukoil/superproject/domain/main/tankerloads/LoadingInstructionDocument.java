package com.icicall.lukoil.superproject.domain.main.tankerloads;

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
import java.util.UUID;

/**
 * Документы погрузочной инструкции.
 */
@Entity
@Table(name = "loading_instruction_documents")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class LoadingInstructionDocument {

    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id;

    /**
     * Порядковый номер. <br>
     * (Нужен для формирования правильной последовательности
     *  при внесении изменений в сущность документа)
     */
    @Column(name = "ordinal_number", nullable = false)
    @NotNull
    Short ordinalNumber;

    /**
     * Документ инструкции.
     */
    @ManyToOne
    @JoinColumn(name = "loading_instruction_document_type_id", nullable = false)
    @NotNull
    LoadingInstructionDocumentType loadingInstructionDocumentType;

    /**
     * Инструкция.
     */
    @ManyToOne
    @JoinColumn(name = "loading_instruction_id", nullable = false)
    @NotNull
    LoadingInstruction loadingInstruction;

    /**
     * Количество копий.
     */
    @Column(name = "copies_number", nullable = false)
    @NotBlank
    String copiesNumber;

    /**
     * Количество оригиналов.
     */
    @Column(name = "originals_number", nullable = false)
    @NotBlank
    String originalsNumber;

    /**
     * Подпись независимых экспертов. <br>
     * Поле INDEPENDENT INSPECTORS'S COUNTERSIGN
     */
    @Column(name = "independent_inspectors_countersign", nullable = false)
    boolean independentInspectorsCountersign;
}
