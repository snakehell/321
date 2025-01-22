package com.icicall.lukoil.superproject.domain.main.transshipmentacts;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Дополнительные документы к актам слива, отгрузки и перевалки.
 */
@Entity
@Table(name = "transshipment_act_additional_docs")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class AdditionalDocument {
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    @ManyToOne
    @JoinColumn(name = "act_id", nullable = false)
    TransshipmentAct transshipmentAct;

    /**
     * Тип дополнительного документа.
     */
    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    AdditionalDocumentType type;

    /**
     * Номер документа.
     */
    @Column(name = "number", nullable = false)
    @NotNull
    String number;

    /**
     * Дата документа.
     */
    @Column(name = "date", nullable = false)
    @NotNull
    LocalDate date;

    /**
     * Дата штампа.
     */
    @Column(name = "stamp_date")
    LocalDate stampDate;

    /**
     * Количество оригиналов.
     */
    @Column(name = "originals_number")
    Integer originalsNumber;
}
