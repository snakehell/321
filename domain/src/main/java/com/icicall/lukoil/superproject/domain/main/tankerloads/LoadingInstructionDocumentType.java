package com.icicall.lukoil.superproject.domain.main.tankerloads;

import com.icicall.lukoil.superproject.domain.main.enums.InstructionType;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Тип документа инструкции.
 */
@Entity
@Table(name = "loading_instruction_document_types")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class LoadingInstructionDocumentType {

    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Название документа.
     */
    @Column(name = "name", nullable = false)
    @NotBlank
    String name;

    /**
     * Порядковый номер. <br>
     * (Нужен для провильного порядка обязательных документов)
     */
    @Column(name = "default_ordinal_number")
    Short defaultOrdinalNumber;

    /**
     * Количество копий.
     */
    @Column(name = "default_copies_number", nullable = false)
    @NotBlank
    String defaultCopiesNumber;

    /**
     * Количество оригиналов.
     */
    @Column(name = "default_originals_number", nullable = false)
    @NotBlank
    String defaultOriginalsNumber;

    /**
     * Обязательный документ.
     */
    @Column(name = "binding", nullable = false)
    boolean binding;

    /**
     * Признак отображения.
     * Для возможности не добавлять документы, которые больше не используются.
     */
    @Column(name = "activity", nullable = false)
    boolean activity = true;

    /**
     * Тип инструкции.
     */
    @Column(name = "instruction_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    InstructionType instructionType;
}
