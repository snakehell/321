package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionsSearchCriteria;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionShipmentStatus.UNSPECIFIED;

@Mapper
public abstract class PlanBatchCopyStrategy implements CopyStrategy<PlanBatchDto> {

    @Autowired
    TankerloadService tankerloadService;

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "number", ignore = true)
    @Mapping(target = "shippingPeriod", expression = "java(java.time.YearMonth.now())")
    @Mapping(target = "creationDate", expression = "java(java.time.LocalDate.now())")
    @Mapping(target = "amount", ignore = true)
    @Mapping(target = "transportationOrder", ignore = true)
    @Mapping(target = "shippingDocument", ignore = true)
    @Mapping(target = "readinessStatus", ignore = true)
    @Mapping(target = "integrationVersion", ignore = true)
    @Mapping(target = "subsoilTractVolumes", ignore = true)
    @Mapping(target = "childPlanBatches", ignore = true)
    @Mapping(target = "parentPlanBatches", ignore = true)
    @Mapping(target = "transportationOrderAuthorityDocument", ignore = true)
    @Mapping(target = "refineryConfirmationAuthorityDocument", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "exportScheduleChangeDate", ignore = true)
    @Mapping(target = "exportScheduleChangeNumber", ignore = true)
    @Mapping(target = "copy", constant = "true")
    public abstract PlanBatchDto copy(PlanBatchDto source);

    @AfterMapping
    protected PlanBatchDto bind(PlanBatchDto initialPlanBatch,
                                @MappingTarget PlanBatchDto.PlanBatchDtoBuilder planBatchDtoBuilder) {
        PlanBatchDto planBatch = planBatchDtoBuilder.build();

        var searchCriteria = TankerloadPositionsSearchCriteria.builder()
                .planBatchId(initialPlanBatch.getId())
                .onlyActive(true)
                .build();

        List<TankerloadPositionDto> copiedPositions = tankerloadService.getAllTankerloadPositions(searchCriteria)
                .stream()
                .filter(p -> isPositionSuitable(p.getTankerload(), planBatch))
                .peek(p -> {
                    p.setId(UUID.randomUUID());
                    p.setPlanBatch(planBatch);
                    p.setNetVolume(null);
                    p.setLoadingInstruction(null);
                    p.setBalance(false);
                    p.setBillOfLadingPlanNumber(null);
                    p.setCopyOrNew(true);
                    p.setTankerloadPositionShipmentStatus(UNSPECIFIED);
                })
                .collect(Collectors.toList());

        boolean hasInitialPosition = copiedPositions.stream()
                .anyMatch(TankerloadPositionDto::isInitial);

        if (!hasInitialPosition) {
            tankerloadService.findInitialPosition(copiedPositions)
                    .ifPresent(p -> p.setInitial(true));
        }

        planBatch.setCopiedTankerloadPositions(copiedPositions);
        setEmptyFieldsForPlanBatch(initialPlanBatch, planBatch);

        return planBatch;
    }

    private boolean isPositionSuitable(TankerloadDto tankerloadDto, PlanBatchDto planBatch) {
        YearMonth shippingPeriod = planBatch.getShippingPeriod();

        if (tankerloadDto.isTransferring()) {
            return !shippingPeriod.isBefore(tankerloadDto.getPlanBatchSince())
                    && !shippingPeriod.isAfter(tankerloadDto.getPlanBatchTill());
        }

        var shippingDateTill = tankerloadDto.getShippingDateTill();

        return !shippingDateTill.isBefore(shippingPeriod.atDay(1))
                && !shippingDateTill.isAfter(shippingPeriod.atEndOfMonth());
    }

    private void setEmptyFieldsForPlanBatch(PlanBatchDto initialPlanBatch, PlanBatchDto planBatch) {
        if (initialPlanBatch.getPlanBatchType() == PlanBatchType.AGENT_OIL
                ||  initialPlanBatch.getPlanBatchType() == PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION) {
            planBatch.setDeparturePoint(null);
            planBatch.setDestinationPoint(null);
            planBatch.setCargoFlow(null);
        }
    }
}
