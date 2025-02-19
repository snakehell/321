package com.icicall.lukoil.superproject.application.portshipments;

import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentReportDto;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentsPrintedForm;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PortShipmentsService {

    PortShipmentsReportQuery portShipmentsReportQuery;
    PortShipmentsPrintedFormQuery portShipmentsPrintedFormQuery;

    public List<PortShipmentReportDto> getReports(@NonNull PortShipmentSearchCriteria searchCriteria) {
        return portShipmentsReportQuery.perform(searchCriteria)
                .stream()
                .collect(Collectors.groupingBy(PortShipmentReportDto::getPort))
                .values().stream()
                .flatMap(this::processGroup)
                .collect(Collectors.toList());
    }

    private Stream<PortShipmentReportDto> processGroup(List<PortShipmentReportDto> group) {
        return IntStream.range(0, group.size())
                .mapToObj(i -> {
                    PortShipmentReportDto item = group.get(i);
                    item.setNumber(i + 1);
                    item.setSummaryVolumes(calculateSummaryVolumes(item));
                    return item;
                });
    }

    private List<PortShipmentReportDto.ActData.VolumeHolder> calculateSummaryVolumes(PortShipmentReportDto item) {
        return new ArrayList<>(item.getActs()
                .stream()
                .collect(Collectors.groupingBy(
                        PortShipmentReportDto.ActData::getDate,
                        TreeMap::new,
                        Collectors.collectingAndThen(Collectors.toList(), this::buildVolumeHolder)))
                .values());
    }

    private PortShipmentReportDto.ActData.VolumeHolder buildVolumeHolder(List<PortShipmentReportDto.ActData> acts) {
        return PortShipmentReportDto.ActData.VolumeHolder.builder()
                .netVolume(calculateSummaryVolume(acts, PortShipmentReportDto.ActData.VolumeHolder::getNetVolume))
                .grossVolume(calculateSummaryVolume(acts, PortShipmentReportDto.ActData.VolumeHolder::getGrossVolume))
                .barrelVolume(calculateSummaryVolume(acts, PortShipmentReportDto.ActData.VolumeHolder::getBarrelVolume))
                .build();
    }

    private BigDecimal calculateSummaryVolume(
            List<PortShipmentReportDto.ActData> acts,
            Function<PortShipmentReportDto.ActData.VolumeHolder, BigDecimal> volumeExtractor) {

        return acts.stream()
                .map(PortShipmentReportDto.ActData::getVolumeHolder)
                .map(volumeExtractor)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<PortShipmentsPrintedForm> getPrintedForm(@NotNull PortShipmentSearchCriteria searchCriteria) {
        return portShipmentsPrintedFormQuery.perform(searchCriteria);
    }
}
