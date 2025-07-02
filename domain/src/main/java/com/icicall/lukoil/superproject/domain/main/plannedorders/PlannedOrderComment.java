package com.icicall.lukoil.superproject.domain.main.plannedorders;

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
 * Комментарии заявки на транспортировку.
 */
@Entity
@Audited
@Getter
@Setter
@Table(name = "planned_order_comments")
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PlannedOrderComment {

    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Номер сортировки.
     */
    @Column(name = "sort_number")
    Integer sortNumber;

    /**
     * Комментарий.
     */
    @NotBlank
    @Column(name = "comment", nullable = false)
    String comment;

    /**
     * Заявка.
     */
    @ManyToOne
    @NotNull
    @JoinColumn(name = "planned_order_id", nullable = false)
    PlannedOrder plannedOrder;
}
