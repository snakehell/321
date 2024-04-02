package com.icicall.lukoil.superproject.domain.main.tankerloads;

import com.icicall.lukoil.superproject.domain.main.unloadpoints.UnloadPoint;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Пункты разгрузки погрузочной инструкции.
 */
@Entity
@Table(name = "loading_instruction_unload_points")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class LoadingInstructionUnloadPoint {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id;

    /**
     * Инструкция.
     */
    @ManyToOne
    @JoinColumn(name = "loading_instruction_id", nullable = false)
    @NotNull
    LoadingInstruction loadingInstruction;

    /**
     * Пункт разгрузки.
     */
    @ManyToOne
    @JoinColumn(name = "unload_point_id", nullable = false)
    @NotNull
    UnloadPoint unloadPoint;

    /**
     * Номер коносамента.
     */
    @Column(name = "bill_of_lading_number")
    Integer billOfLadingNumber;
}
