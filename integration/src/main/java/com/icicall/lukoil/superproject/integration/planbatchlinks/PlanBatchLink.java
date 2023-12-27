package com.icicall.lukoil.superproject.integration.planbatchlinks;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collection;

/**
 * Связь плановых партий.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlanBatchLink {
    /**
     * Уникальный ID связи плановых партий.
     */
    String id;

    /**
     * Уникальный номер плановой партии.
     */
    String planBatchNumber;

    /**
     * Признак удаления (X - удалено, пусто - не удалено).
     */
    Boolean deleted;

    /**
     * Список связанных плановых партий.
     */
    Collection<PlanBatchLinkPosition> positions;
}
