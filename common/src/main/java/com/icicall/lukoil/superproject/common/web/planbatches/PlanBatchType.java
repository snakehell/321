package com.icicall.lukoil.superproject.common.web.planbatches;

import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.List;

/**
 * Тип плановой партии.
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum PlanBatchType {

    /**
     * Нефтепродукты.
     */
    OIL_PRODUCTS(KsssCodeConstants.PlanBatchTypes.OIL_PRODUCTS),

    /**
     * Комиссионная нефть с транспортировкой.
     */
    COMMISSION_OIL_WITH_TRANSPORTATION(KsssCodeConstants.PlanBatchTypes.COMMISSION_OIL_WITH_TRANSPORTATION),

    /**
     * Комиссионная нефть без транспортировки.
     */
    COMMISSION_OIL_WITHOUT_TRANSPORTATION(KsssCodeConstants.PlanBatchTypes.COMMISSION_OIL_WITHOUT_TRANSPORTATION),

    /**
     * Агентская нефть.
     */
    AGENT_OIL(KsssCodeConstants.PlanBatchTypes.AGENT_OIL),

    /**
     * Закупочная партия.
     */
    PURCHASING_BATCH(KsssCodeConstants.PlanBatchTypes.PURCHASING_BATCH);

    List<String> codes;

    public static PlanBatchType getByBusinessOperationCode(String code) {
        if (KsssCodeConstants.PlanBatchTypes.OIL_PRODUCTS.contains(code)) {
            return OIL_PRODUCTS;
        }
        if (KsssCodeConstants.PlanBatchTypes.COMMISSION_OIL_WITH_TRANSPORTATION.contains(code)) {
            return COMMISSION_OIL_WITH_TRANSPORTATION;
        }
        if (KsssCodeConstants.PlanBatchTypes.COMMISSION_OIL_WITHOUT_TRANSPORTATION.contains(code)) {
            return COMMISSION_OIL_WITHOUT_TRANSPORTATION;
        }
        if (KsssCodeConstants.PlanBatchTypes.AGENT_OIL.contains(code)) {
            return AGENT_OIL;
        }
        if (KsssCodeConstants.PlanBatchTypes.PURCHASING_BATCH.contains(code)) {
            return PURCHASING_BATCH;
        }
        return null;
    }
}
