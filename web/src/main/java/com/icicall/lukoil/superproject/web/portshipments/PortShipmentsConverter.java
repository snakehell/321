package com.icicall.lukoil.superproject.web.portshipments;

import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentDto;
import com.icicall.lukoil.superproject.common.web.utils.LocalizedNameProvider;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
abstract class PortShipmentsConverter<T> {

    LocaleController localeController;
    ResourceBundle applicationBundle;

    protected abstract List<T> convert(List<PortShipmentDto> portShipments);

    protected boolean hasLoadingInstructions(PortShipmentDto portShipment) {
        return !portShipment.getInstructions().isEmpty();
    }

    protected String getNotes(PortShipmentDto portShipment, String separator) {
        return String.join(separator, portShipment.getNotes());
    }

    protected String getShipDates(PortShipmentDto portShipment,
                                  String separator) {

        return portShipment.getActs()
                .stream()
                .map(PortShipmentDto.ActData::getDeliveryDate)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .map(DateUtils.getDateFormatter()::format)
                .collect(Collectors.joining(separator));
    }

    protected String resolveDestination(PortShipmentDto portShipment,
                                        boolean hasLoadingInstructions) {

        return hasLoadingInstructions
                ? getDestination(portShipment)
                : portShipment.getTankerloadDestination();
    }

    private String getDestination(PortShipmentDto portShipment) {
        return portShipment.getInstructions()
                .stream()
                .map(PortShipmentDto.InstructionData::getDestinations)
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .collect(Collectors.joining(", "));
    }

    protected BigDecimal calculateTotalVolume(List<PortShipmentDto.ActData> acts,
                                              Function<PortShipmentDto.ActData.VolumeHolder, BigDecimal> extractor) {
        return acts.stream()
                .map(PortShipmentDto.ActData::getVolumeHolder)
                .map(extractor)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    protected String getBuyer(PortShipmentDto portShipment) {
        return portShipment.getInstructions()
                .stream()
                .map(PortShipmentDto.InstructionData::getBuyer)
                .map(getLocalizedFunction())
                .collect(Collectors.joining(", "));
    }

    protected String getContract(PortShipmentDto portShipment) {
        val contracts = portShipment.getPlanBatches()
                .stream()
                .map(PortShipmentDto.PlanBatchData::getContract)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (contracts.size() == 1) {
            return contracts.iterator().next().getFullNumber();
        } else if (contracts.size() > 1) {
            return applicationBundle.getString("asterisk");
        }

        return null;
    }

    protected String getOilType(PortShipmentDto portShipment) {
        val oilTypes = portShipment.getPlanBatches()
                .stream()
                .map(PortShipmentDto.PlanBatchData::getOilType)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (oilTypes.size() == 1) {
            return getLocalizedFunction().apply(oilTypes.iterator().next());
        } else if (oilTypes.size() > 1) {
            return applicationBundle.getString("asterisk");
        }

        return null;
    }

    protected String getCpDates(PortShipmentDto portShipment,
                                String separator) {

        return portShipment.getInstructions()
                .stream()
                .map(PortShipmentDto.InstructionData::getCharterPartyDate)
                .filter(Objects::nonNull)
                .sorted()
                .map(DateUtils.getDateFormatter()::format)
                .collect(Collectors.joining(separator));
    }

    protected String getSurveyorName(PortShipmentDto portShipment) {
        return getLocalizedFunction().apply(portShipment.getSurveyor());
    }

    protected Function<LocalizedNameProvider, String> getLocalizedFunction() {
        return localizedName -> localizedName.getLocalizedName(localeController.getLocale());
    }
}
