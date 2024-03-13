package com.icicall.lukoil.superproject.common.utils;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import lombok.experimental.UtilityClass;

@UtilityClass
public class PlanBatchTypeUtils {

    public boolean isCommissionOilWithoutTransportationBySea(PlanBatchDto planBatch) {
        return isSeaPlanBatch(planBatch, PlanBatchType.COMMISSION_OIL_WITHOUT_TRANSPORTATION);
    }

    public boolean isCommissionOilWithTransportationBySea(PlanBatchDto planBatch) {
        return isSeaPlanBatch(planBatch, PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION);
    }

    private boolean isSeaPlanBatch(PlanBatchDto planBatch, PlanBatchType planBatchType) {
        return planBatch != null
                && planBatch.getPlanBatchType() == planBatchType
                && planBatch.getBusinessOperation().getShipmentCondition().isSea();
    }
}
