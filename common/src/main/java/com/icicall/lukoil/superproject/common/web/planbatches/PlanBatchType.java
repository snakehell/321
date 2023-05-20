package com.icicall.lukoil.superproject.common.web.planbatches;

import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Collections;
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
    OIL_PRODUCTS(KsssCodeConstants.PlanBatchTypes.OIL_PRODUCTS, List.of(CargoType.OIL_PRODUCT)),

    /**
     * Комиссионная нефть с транспортировкой.
     */
    COMMISSION_OIL_WITH_TRANSPORTATION(KsssCodeConstants.PlanBatchTypes.COMMISSION_OIL_WITH_TRANSPORTATION,
            List.of(CargoType.OIL)),

    /**
     * Комиссионная нефть без транспортировки.
     */
    COMMISSION_OIL_WITHOUT_TRANSPORTATION(KsssCodeConstants.PlanBatchTypes.COMMISSION_OIL_WITHOUT_TRANSPORTATION,
            List.of(CargoType.OIL)),

    /**
     * Агентская нефть.
     */
    AGENT_OIL(KsssCodeConstants.PlanBatchTypes.AGENT_OIL, List.of(CargoType.OIL)),

    /**
     * Закупочная партия.
     */
    PURCHASING_BATCH(KsssCodeConstants.PlanBatchTypes.PURCHASING_BATCH,
            List.of(CargoType.OIL, CargoType.GAS_CONDENSATE));

    List<String> codes;
    List<CargoType> cargoTypes;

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

    public static List<PlanBatchType> getByCargoType(CargoType cargoType) {
        switch (cargoType) {
            case OIL:
                return List.of(COMMISSION_OIL_WITH_TRANSPORTATION,
                        COMMISSION_OIL_WITHOUT_TRANSPORTATION,
                        AGENT_OIL,
                        PURCHASING_BATCH);

            case OIL_PRODUCT:
                return List.of(OIL_PRODUCTS);

            case GAS_CONDENSATE:
                return List.of(PURCHASING_BATCH);

            default:
                return Collections.emptyList();
        }
    }
}
