package com.icicall.lukoil.superproject.web.portshipments;

import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentDto;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentGroupItem;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_SEPARATOR;

@Component
@ViewScoped
public class PortShipmentsPrintedFormConverter extends PortShipmentsConverter<PortShipmentsPrintedForm> {

    public PortShipmentsPrintedFormConverter(ResourceBundle applicationBundle,
                                             LocaleController localeController) {
        super(localeController, applicationBundle);
    }

    @Override
    public List<PortShipmentsPrintedForm> convert(List<PortShipmentDto> portShipments) {
        return portShipments.stream()
                .collect(Collectors.groupingBy(PortShipmentDto::getPort))
                .entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(this::convert)
                .collect(Collectors.toList());
    }

    private PortShipmentsPrintedForm convert(Map.Entry<PortShipmentGroupItem, List<PortShipmentDto>> entry) {
        List<PortShipmentDto> group = entry.getValue();

        List<PortShipmentsPrintedFormPosition> positions = IntStream.range(0, group.size())
                .mapToObj(i -> {
                    PortShipmentDto portShipment = group.get(i);
                    return buildPosition(portShipment, i + 1);
                })
                .collect(Collectors.toList());

        return PortShipmentsPrintedForm.builder()
                .port(getLocalizedFunction().apply(entry.getKey()))
                .positions(positions)
                .build();
    }

    private PortShipmentsPrintedFormPosition buildPosition(PortShipmentDto portShipment,
                                                           int number) {

        boolean hasLoadingInstructions = hasLoadingInstructions(portShipment);

        List<PortShipmentsPrintedFormPosition.ActSummary> actSummaries;

        List<PortShipmentDto.ActData> acts = portShipment.getActs();
        if (!CollectionUtils.isEmpty(acts)) {
            TreeMap<LocalDate, PortShipmentsPrintedFormPosition.ActSummary> groupedActs = acts.stream()
                    .collect(Collectors.groupingBy(
                            PortShipmentDto.ActData::getDate,
                            TreeMap::new,
                            Collectors.collectingAndThen(Collectors.toList(), actList ->
                                    PortShipmentsPrintedFormPosition.ActSummary.builder()
                                            .date(DateUtils.convertToDate(actList.get(0).getDate()))
                                            .netVolume(calculateTotalVolume(actList,
                                                    PortShipmentDto.ActData.VolumeHolder::getNetVolume))
                                            .grossVolume(calculateTotalVolume(actList,
                                                    PortShipmentDto.ActData.VolumeHolder::getGrossVolume))
                                            .barrelVolume(calculateTotalVolume(actList,
                                                    PortShipmentDto.ActData.VolumeHolder::getBarrelVolume))
                                            .build())
                    ));

            actSummaries = new ArrayList<>(groupedActs.values());
        } else {
            actSummaries = List.of(PortShipmentsPrintedFormPosition.ActSummary.builder().build());
        }

        return PortShipmentsPrintedFormPosition.builder()
                .number(number)
                .position(portShipment.getPosition())
                .shippingDateSince(portShipment.getShippingDateSince())
                .shippingDateTill(portShipment.getShippingDateTill())
                .notes(getNotes(portShipment, LINE_SEPARATOR))
                .shipDates(getShipDates(portShipment, LINE_SEPARATOR))
                .tankerName(portShipment.getTankerName())
                .plannedVolume(portShipment.getPlannedVolume())
                .actSummaries(actSummaries)
                .unloadPoint(resolveDestination(portShipment, hasLoadingInstructions))
                .hasLoadingInstructions(hasLoadingInstructions)
                .status(portShipment.getStatus())
                .grade(getOilType(portShipment))
                .buyer(getBuyer(portShipment))
                .tankerFlag(portShipment.getTankerFlag())
                .contract(getContract(portShipment))
                .charterPartyDates(getCpDates(portShipment, LINE_SEPARATOR))
                .surveyor(getSurveyorName(portShipment))
                .build();
    }
}
