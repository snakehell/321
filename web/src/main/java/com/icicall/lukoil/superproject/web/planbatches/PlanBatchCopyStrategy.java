package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public abstract class PlanBatchCopyStrategy implements CopyStrategy<PlanBatchDto> {
    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "number", ignore = true)
    @Mapping(target = "shippingPeriod", expression = "java(java.time.YearMonth.now())")
    @Mapping(target = "creationDate", expression = "java(java.time.LocalDate.now())")
    @Mapping(target = "transportationOrder", ignore = true)
    @Mapping(target = "readinessStatus", ignore = true)
    @Mapping(target = "integrationVersion", ignore = true)
    @Mapping(target = "executive", ignore = true)
    @Mapping(target = "subsoilTractVolumes", ignore = true)
    @Mapping(target = "childPlanBatches", ignore = true)
    @Mapping(target = "parentPlanBatches", ignore = true)
    public abstract PlanBatchDto copy(PlanBatchDto source);
}
