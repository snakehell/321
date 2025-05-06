package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;

import java.math.BigDecimal;
import java.util.Map;

public interface PlanBatchesForAddingToTankerloadPositionsQuery {

    /**
     * Получает мапу доступных для привязки плановых партий и их объемов "Отгружено нетто Гост"
     * для погрузочной инструкции в ее редакторе.
     *
     * @param loadingInstruction погрузочная инструкция для фильтрации партий.
     * @return Мапа партий и их объемов "Отгружено нетто Гост".
     *         Если объем для партии не найден, заполняется нулем.
     */
    Map<PlanBatch, BigDecimal> perform(LoadingInstructionDto loadingInstruction);
}
