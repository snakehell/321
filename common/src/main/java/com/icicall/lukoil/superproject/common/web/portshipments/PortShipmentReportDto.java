package com.icicall.lukoil.superproject.common.web.portshipments;

import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionShipmentStatus;
import lombok.Builder;
import lombok.Data;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Data
@Builder
public class PortShipmentReportDto {
    PortShipmentGroupItem port;
    int number;
    String position;
    LocalDate shippingDateSince;
    LocalDate shippingDateTill;
    String tankerName;
    BigDecimal plannedVolume;
    TankerloadPositionShipmentStatus status;
    String tankerFlag;
    CounterpartyDto surveyor;
    String tankerloadDestination;
    List<String> notes;
    List<ActData> acts;
    List<PlanBatchData> planBatches;
    List<InstructionData> instructions;

    // Вспомогательная структура для упорядоченного хранения суммированных объемов в порядке
    // соответствующих им дат
    List<ActData.VolumeHolder> summaryVolumes;

    public String getFormattedNotes() {
        return String.join("<br/>", notes);
    }

    public boolean hasLoadingInstructions() {
        return !instructions.isEmpty();
    }

    public String getFormattedDestinations() {
        return instructions.stream()
                .map(InstructionData::getDestinations)
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .collect(Collectors.joining(", "));
    }

    public List<CounterpartyDto> getBuyers() {
        return instructions.stream()
                .map(InstructionData::getBuyer)
                .collect(Collectors.toList());
    }

    public String getFormattedCharterPartyDates() {
        return instructions.stream()
                .map(InstructionData::getCharterPartyDate)
                .filter(Objects::nonNull)
                .sorted()
                .map(DateUtils.getDateFormatter()::format)
                .collect(Collectors.joining("<br/>"));
    }

    public LocalDate getFirstCpDate() {
        return getFirstDate(instructions, InstructionData::getCharterPartyDate);
    }

    public LocalDate getFirstShipDate() {
        return getFirstDate(acts, ActData::getDeliveryDate);
    }

    public LocalDate getFirstBlDate() {
        return getFirstDate(acts, ActData::getDate);
    }

    private <T> LocalDate getFirstDate(Collection<T> collection,
                                       Function<T, LocalDate> dateMapper) {

        return collection.stream()
                .map(dateMapper)
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .orElse(null);
    }

    public String getFormattedShipDates() {
        return getFormatterUniqDates(ActData::getDeliveryDate);
    }

    public String getFormattedBlDates() {
        return getFormatterUniqDates(ActData::getDate);
    }

    private String getFormatterUniqDates(Function<ActData, LocalDate> dateMapper) {
        return acts.stream()
                .map(dateMapper)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .map(DateUtils.getDateFormatter()::format)
                .collect(Collectors.joining("<br/>"));
    }

    public BigDecimal getSummaryGross() {
        return getSummary(ActData.VolumeHolder::getGrossVolume);
    }

    public BigDecimal getSummaryNet() {
        return getSummary(ActData.VolumeHolder::getNetVolume);
    }

    public BigDecimal getSummaryBarrel() {
        return getSummary(ActData.VolumeHolder::getBarrelVolume);
    }

    private BigDecimal getSummary(Function<ActData.VolumeHolder, BigDecimal> mapper) {
        return summaryVolumes.stream()
                .map(mapper)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Value
    @Builder
    public static class ActData {
        LocalDate date;
        LocalDate deliveryDate;
        VolumeHolder volumeHolder;

        @Value
        @Builder
        public static class VolumeHolder {
            BigDecimal netVolume;
            BigDecimal grossVolume;
            BigDecimal barrelVolume;
        }
    }

    @Value
    @Builder
    public static class PlanBatchData {
        OilTypeDto oilType;
        ContractDto contract;
    }

    @Value
    @Builder
    public static class InstructionData {
        CounterpartyDto buyer;
        List<String> destinations;
        LocalDate charterPartyDate;
    }
}
