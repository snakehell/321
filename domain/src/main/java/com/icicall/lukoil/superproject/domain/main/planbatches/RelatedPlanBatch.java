package com.icicall.lukoil.superproject.domain.main.planbatches;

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
 * Связанные плановые партии.
 */
@Entity
@Table(name = "related_plan_batches")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class RelatedPlanBatch {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Родительская плановая партия.
     */
    @ManyToOne
    @JoinColumn(name = "plan_batch_parent_id", nullable = false)
    @NotNull
    PlanBatch parentPlanBatch;

    /**
     * Дочерняя плановая партия.
     */
    @ManyToOne
    @JoinColumn(name = "plan_batch_child_id", nullable = false)
    @NotNull
    PlanBatch childPlanBatch;
}
