package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPrintedFormDto;
import com.icicall.lukoil.superproject.web.utils.TransshipmentActNamingHelper;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.text.MessageFormat;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.COMMA;
import static com.icicall.lukoil.superproject.web.utils.Constants.COMMA_LINE_SEPARATOR;

@Component
@ViewScoped
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class TankerloadPrintedFormConverter {

    ResourceBundle applicationBundle;
    TransshipmentActNamingHelper transshipmentActNamingHelper;

    public TankerloadPrintedFormConverter(TransshipmentActNamingHelper transshipmentActNamingHelper) {
        final String applicationRu = "com.icicall.lukoil.superproject.web.Application";
        applicationBundle = ResourceBundle.getBundle(applicationRu, new Locale("ru"));

        this.transshipmentActNamingHelper = transshipmentActNamingHelper;
    }

    public List<TankerloadPrintedForm> convert(List<TankerloadPrintedFormDto> items) {
        return items.stream()
                .map(this::build)
                .toList();
    }

    private TankerloadPrintedForm build(TankerloadPrintedFormDto item) {
        return TankerloadPrintedForm.builder()
                .tankerloadId(item.getTankerloadId())
                .cargoType(item.getCargoType())
                .deleted(item.isDeleted())
                .loadingStatus(item.getLoadingStatus())
                .departurePointName(item.getDeparturePointName())
                .loadingOrderPosition(item.getLoadingOrderPosition())
                .berth(item.getBerth())
                .shippingDateSince(item.getShippingDateSince())
                .shippingDateTill(item.getShippingDateTill())
                .actualLoadingDate(item.getActualLoadingDate())
                .tankerName(item.getTankerName())
                .tankerFlag(item.getTankerFlag())
                .plannedGrossVolume(item.getPlannedGrossVolume())
                .plannedNetVolume(item.getPlannedNetVolume())
                .shippedGrossVolume(item.getShippedGrossVolume())
                .shippedNetVolume(item.getShippedNetVolume())
                .shippedBarrels(item.getShippedBarrels())
                .unloadPoint(buildUnloadPoint(item))
                .loadingInstructionCustomerNames(buildLoadingInstructionCustomerNames(item))
                .loadingInstructionDocumentNumbers(buildLoadingInstructionDocumentNumbers(item))
                .cargo(buildCargo(item))
                .linkedPlanBatches(buildLinkedPlanBatches(item))
                .linkedTransshipmentActs(buildLinkedTransshipmentActs(item))
                .surveyorName(item.getSurveyorName())
                .charterPartyDates(buildCharterPartyDates(item))
                .contracts(buildContracts(item))
                .build();
    }

    private String buildUnloadPoint(TankerloadPrintedFormDto item) {
        return item.getInstructions()
                .stream()
                .map(TankerloadPrintedFormDto.InstructionData::getUnloadPoints)
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .distinct()
                .collect(Collectors.joining(COMMA));
    }

    private String buildLoadingInstructionCustomerNames(TankerloadPrintedFormDto item) {
        return item.getInstructions()
                .stream()
                .map(TankerloadPrintedFormDto.InstructionData::getBuyerName)
                .collect(Collectors.joining(COMMA_LINE_SEPARATOR));
    }

    private String buildLoadingInstructionDocumentNumbers(TankerloadPrintedFormDto item) {
        return item.getInstructions()
                .stream()
                .map(TankerloadPrintedFormDto.InstructionData::getNumber)
                .collect(Collectors.joining(COMMA));
    }

    private String buildCargo(TankerloadPrintedFormDto item) {
        return item.getPlanBatches()
                .stream()
                .map(TankerloadPrintedFormDto.PlanBatchData::getCargo)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.joining(COMMA_LINE_SEPARATOR));
    }

    private String buildLinkedPlanBatches(TankerloadPrintedFormDto item) {
        return item.getPlanBatches()
                .stream()
                .map(this::formatPlanBatch)
                .distinct()
                .collect(Collectors.joining(COMMA));
    }

    private String formatPlanBatch(TankerloadPrintedFormDto.PlanBatchData planBatch) {
        return planBatch.getPlanBatchId()
                + Optional.ofNullable(planBatch.getRouteTelegramNumber())
                    .map(num -> MessageFormat.format(applicationBundle.getString("bracketsFormat"), num))
                    .map(message -> " " + message)
                    .orElse("");
    }

    private String buildLinkedTransshipmentActs(TankerloadPrintedFormDto item) {
        return item.getTransshipmentActs()
                .stream()
                .map(act -> transshipmentActNamingHelper.getName(act, applicationBundle))
                .distinct()
                .collect(Collectors.joining(COMMA));
    }

    private String buildCharterPartyDates(TankerloadPrintedFormDto item) {
        return item.getInstructions()
                .stream()
                .map(TankerloadPrintedFormDto.InstructionData::getCharterPartyDate)
                .filter(Objects::nonNull)
                .map(DateUtils.getDateFormatter()::format)
                .collect(Collectors.joining(COMMA_LINE_SEPARATOR));
    }

    private String buildContracts(TankerloadPrintedFormDto item) {
        return item.getPlanBatches()
                .stream()
                .map(TankerloadPrintedFormDto.PlanBatchData::getContracts)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.joining(COMMA));
    }
}
