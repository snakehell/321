package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPrintedFormDto;
import com.icicall.lukoil.superproject.common.web.utils.NameHolder;
import com.icicall.lukoil.superproject.web.formatters.MultipleStringFormatter;
import com.icicall.lukoil.superproject.web.utils.EnumsNamingHelper;
import com.icicall.lukoil.superproject.web.utils.TransshipmentActNamingHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.web.utils.Constants.COMMA;
import static com.icicall.lukoil.superproject.web.utils.Constants.COMMA_LINE_SEPARATOR;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class TankerloadPrintedFormConverter {

    ResourceBundle applicationBundle;
    TransshipmentActNamingHelper transshipmentActNamingHelper;
    EnumsNamingHelper enumsNamingHelper;
    LocaleController localeController;
    CargoNameFormatter cargoNameFormatter;
    MultipleStringFormatter multipleStringFormatter;

    public List<TankerloadPrintedForm> convert(List<TankerloadPrintedFormDto> items) {
        return items.stream()
                .map(this::build)
                .toList();
    }

    private TankerloadPrintedForm build(TankerloadPrintedFormDto item) {
        return TankerloadPrintedForm.builder()
                .tankerloadId(item.getTankerloadId())
                .cargoType(enumsNamingHelper.translateEnum(item.getCargoType()))
                .deleted(item.isDeleted()
                        ? applicationBundle.getString("deleted")
                        : applicationBundle.getString("notDeleted"))
                .loadingStatus(enumsNamingHelper.translateEnum(item.getLoadingStatus()))
                .departurePointName(item.getDeparturePoint().getLocalizedName(localeController.getLocale()))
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
                .customers(buildCustomers(item))
                .loadingInstructionDocumentNumbers(buildLoadingInstructionDocumentNumbers(item))
                .cargo(cargoNameFormatter.format(item.getCargoNames()))
                .linkedPlanBatches(buildLinkedPlanBatches(item))
                .linkedTransshipmentActs(buildLinkedTransshipmentActs(item))
                .surveyorName(extractField(item.getSurveyor(),
                        surveyor -> surveyor.getLocalizedName(localeController.getLocale())))
                .charterPartyDates(buildCharterPartyDates(item))
                .contracts(buildContracts(item))
                .build();
    }

    private String buildUnloadPoint(TankerloadPrintedFormDto item) {
        return Optional.of(item.getInstructions()
                        .stream()
                        .map(TankerloadPrintedFormDto.InstructionData::getUnloadPoints)
                        .flatMap(unloadPoints -> Optional.ofNullable(unloadPoints)
                                .filter(list -> !list.isEmpty())
                                .map(List::stream)
                                .orElseGet(() -> Stream.ofNullable(item.getUnloadPoint())))
                        .filter(StringUtils::hasText)
                        .distinct()
                        .collect(Collectors.joining(COMMA)))
                .filter(StringUtils::hasText)
                .orElseGet(item::getUnloadPoint);
    }

    private String buildCustomers(TankerloadPrintedFormDto item) {
        Function<TankerloadPrintedFormDto, List<NameHolder>> customersProvider =
                item.getCargoType() == CargoType.OIL
                        ? this::extractInstructionCustomers
                        : TankerloadPrintedFormDto::getPositionCustomers;

        return formatCustomerNames(customersProvider.apply(item));
    }

    private List<NameHolder> extractInstructionCustomers(TankerloadPrintedFormDto item) {
        return item.getInstructions()
                .stream()
                .map(TankerloadPrintedFormDto.InstructionData::getBuyer)
                .toList();
    }

    private String formatCustomerNames(List<NameHolder> customers) {
        return customers.stream()
                .map(customer -> customer.getLocalizedName(localeController.getLocale()))
                .collect(Collectors.joining(COMMA_LINE_SEPARATOR));
    }

    private String buildLoadingInstructionDocumentNumbers(TankerloadPrintedFormDto item) {
        return item.getInstructions()
                .stream()
                .map(TankerloadPrintedFormDto.InstructionData::getNumber)
                .collect(Collectors.joining(COMMA));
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
                    .map(num -> " (" + num + ")")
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
        return item.getCargoType() == CargoType.OIL
                ? extractOilContracts(item)
                : multipleStringFormatter.format(item.getPositionContractNumbers(), COMMA);
    }

    private String extractOilContracts(TankerloadPrintedFormDto item) {
        return item.getPlanBatches()
                .stream()
                .map(TankerloadPrintedFormDto.PlanBatchData::getContracts)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.joining(COMMA));
    }
}
