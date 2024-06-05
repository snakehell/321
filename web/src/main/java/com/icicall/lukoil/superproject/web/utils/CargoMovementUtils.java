package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionDto;
import lombok.experimental.UtilityClass;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.SupplyConditionKsss.CFR;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.SupplyConditionKsss.FOB;

@UtilityClass
public class CargoMovementUtils {

    public boolean isNotFobOrCfrSupplyCondition(SupplyConditionDto supplyCondition) {
        return supplyCondition != null && !supplyCondition.getCode().equals(FOB)
                && !supplyCondition.getCode().equals(CFR);
    }
}
