package com.icicall.lukoil.superproject.web.portshipments;

import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentDto;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;
import static com.icicall.lukoil.superproject.web.utils.FormatUtils.formatDecimalValue;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PortShipmentsReportConverter extends PortShipmentsConverter<PortShipmentReportItem> {

    public PortShipmentsReportConverter(ResourceBundle applicationBundle,
                                        LocaleController localeController) {
        super(localeController, applicationBundle);
    }

    @Override
    public List<PortShipmentReportItem> convert(List<PortShipmentDto> portShipments) {
        return portShipments.stream()
                .collect(Collectors.groupingBy(PortShipmentDto::getPort))
                .values()
                .stream()
                .flatMap(this::processGroup)
                .collect(Collectors.toList());
    }

    private Stream<PortShipmentReportItem> processGroup(List<PortShipmentDto> group) {
        return IntStream.range(0, group.size())
                .mapToObj(i -> {
                    PortShipmentDto portShipment = group.get(i);
                    return buildReportDto(i + 1,
                            portShipment,
                            calculateSummaryVolumeHolders(portShipment));
                });
    }

    private PortShipmentReportItem buildReportDto(
            int ordinalNumber,
            PortShipmentDto portShipment,
            TreeMap<LocalDate, PortShipmentDto.ActData.VolumeHolder> volumeHolderMap) {

        boolean hasLoadingInstructions = hasLoadingInstructions(portShipment);

        return PortShipmentReportItem.builder()
                .port(portShipment.getPort())
                .number(ordinalNumber)
                .position(portShipment.getPosition())
                .shippingDateSince(portShipment.getShippingDateSince())
                .shippingDateTill(portShipment.getShippingDateTill())
                .notes(getNotes(portShipment, LINE_BREAK))
                .firstShipDate(getFirstShipDate(portShipment))
                .shipDates(getShipDates(portShipment, LINE_BREAK))
                .tankerName(portShipment.getTankerName())
                .plannedVolume(portShipment.getPlannedVolume())
                .factGross(getFactValue(volumeHolderMap, PortShipmentDto.ActData.VolumeHolder::getGrossVolume))
                .factNet(getFactValue(volumeHolderMap, PortShipmentDto.ActData.VolumeHolder::getNetVolume))
                .factBbl(getFactValue(volumeHolderMap, PortShipmentDto.ActData.VolumeHolder::getBarrelVolume))
                .summaryFactGross(getSummaryFactValue(volumeHolderMap,
                        PortShipmentDto.ActData.VolumeHolder::getGrossVolume))
                .summaryFactNet(getSummaryFactValue(volumeHolderMap,
                        PortShipmentDto.ActData.VolumeHolder::getNetVolume))
                .summaryFactBbl(getSummaryFactValue(volumeHolderMap,
                        PortShipmentDto.ActData.VolumeHolder::getBarrelVolume))
                .destination(resolveDestination(portShipment, hasLoadingInstructions))
                .hasLoadingInstructions(hasLoadingInstructions)
                .status(portShipment.getStatus())
                .grade(getOilType(portShipment))
                .buyer(getBuyer(portShipment))
                .firstBlDate(getFirstBlDate(volumeHolderMap))
                .blDates(getBlDates(volumeHolderMap))
                .tankerFlag(portShipment.getTankerFlag())
                .contract(getContract(portShipment))
                .firstCpDate(getFirstCpDate(portShipment))
                .cpDates(getCpDates(portShipment, LINE_BREAK))
                .surveyorName(getSurveyorName(portShipment))
                .build();
    }

    private TreeMap<LocalDate, PortShipmentDto.ActData.VolumeHolder> calculateSummaryVolumeHolders(
            PortShipmentDto portShipment) {

        return portShipment.getActs()
                .stream()
                .collect(Collectors.groupingBy(
                        PortShipmentDto.ActData::getDate,
                        TreeMap::new,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                this::calculateTotalVolumes)));
    }

    private PortShipmentDto.ActData.VolumeHolder calculateTotalVolumes(List<PortShipmentDto.ActData> acts) {
        return PortShipmentDto.ActData.VolumeHolder.builder()
                .netVolume(calculateTotalVolume(acts, PortShipmentDto.ActData.VolumeHolder::getNetVolume))
                .grossVolume(calculateTotalVolume(acts, PortShipmentDto.ActData.VolumeHolder::getGrossVolume))
                .barrelVolume(calculateTotalVolume(acts, PortShipmentDto.ActData.VolumeHolder::getBarrelVolume))
                .build();
    }

    private String getFactValue(TreeMap<LocalDate, PortShipmentDto.ActData.VolumeHolder> volumeHolderMap,
                                Function<PortShipmentDto.ActData.VolumeHolder, BigDecimal> volumeExtractor) {
        return volumeHolderMap.values()
                .stream()
                .map(volumeExtractor)
                .map(v -> formatDecimalValue("#,##0.000", v))
                .collect(Collectors.joining(LINE_BREAK));
    }

    private BigDecimal getSummaryFactValue(TreeMap<LocalDate, PortShipmentDto.ActData.VolumeHolder> volumeHolderMap,
                                           Function<PortShipmentDto.ActData.VolumeHolder, BigDecimal> volumeExtractor) {
        return volumeHolderMap.values()
                .stream()
                .map(volumeExtractor)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String getBlDates(TreeMap<LocalDate, PortShipmentDto.ActData.VolumeHolder> volumeHolderMap) {
        DateTimeFormatter formatter = DateUtils.getDateFormatter();

        return volumeHolderMap.keySet()
                .stream()
                .map(formatter::format)
                .collect(Collectors.joining(LINE_BREAK));
    }

    private LocalDate getFirstBlDate(TreeMap<LocalDate, PortShipmentDto.ActData.VolumeHolder> volumeHolderMap) {
        if (volumeHolderMap.isEmpty()) {
            return null;
        }
        return volumeHolderMap.firstKey();
    }

    private LocalDate getFirstShipDate(PortShipmentDto portShipment) {
        return getFirstDate(portShipment.getActs(), PortShipmentDto.ActData::getDeliveryDate);
    }

    private LocalDate getFirstCpDate(PortShipmentDto portShipment) {
        return getFirstDate(portShipment.getInstructions(), PortShipmentDto.InstructionData::getCharterPartyDate);
    }

    private <T> LocalDate getFirstDate(Collection<T> collection,
                                       Function<T, LocalDate> dateMapper) {

        return collection.stream()
                .map(dateMapper)
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .orElse(null);
    }
}
