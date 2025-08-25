package com.icicall.lukoil.superproject.web.plannedorders.uploading;

import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlanningPeriodType;
import com.icicall.lukoil.superproject.web.plannedorders.PlanningPeriod;
import lombok.Value;

import java.util.List;

@Value
public class PlannedOrderUploadContext {
    PlanningPeriod planningPeriod;
    CargoType cargoType;
    int version;
    DataType dataType;
    List<CargoType> availableCargoTypes;

    public PlannedOrderUploadContext(PlanningPeriod planningPeriod, CargoType cargoType, int version) {
        this.planningPeriod = planningPeriod;
        this.cargoType = cargoType;
        this.version = version;

        dataType = resolveDataType(planningPeriod.getType());
        availableCargoTypes = resolveAvailableCargoTypes(planningPeriod);
    }

    boolean isConfigSearchSkipped() {
        return planningPeriod.getType() == PlanningPeriodType.QUARTER
                && cargoType == CargoType.OIL_PRODUCT;
    }

    private DataType resolveDataType(PlanningPeriodType planningPeriodType) {
        return switch (planningPeriodType) {
            case YEAR -> DataType.YEAR_PLANNED_ORDER_UPLOADS;
            case QUARTER -> DataType.QUARTER_PLANNED_ORDER_UPLOADS;
            default -> throw new IllegalStateException("Unexpected planning period type: " + planningPeriod.getType());
        };
    }

    private List<CargoType> resolveAvailableCargoTypes(PlanningPeriod planningPeriod) {
        return switch (planningPeriod.getType()) {
            case YEAR -> List.of(CargoType.OIL, CargoType.OIL_PRODUCT);
            case QUARTER -> List.of(CargoType.OIL);
            default -> throw new IllegalArgumentException("Unsupported planning type: " + planningPeriod.getType());
        };
    }
}
