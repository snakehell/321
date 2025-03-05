package com.icicall.lukoil.superproject.web.components.transshipmentacts;

import com.icicall.ideal.idealfaces.components.datatable.ColumnModel;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import com.icicall.lukoil.superproject.common.web.inventories.ShortageAllocationDto;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActPositionDataDto;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActPositionDataDto.Fields;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActPositionSearchCriteria;
import com.icicall.lukoil.superproject.web.converters.InventoryPositionDataConverter;
import com.icicall.lukoil.superproject.web.converters.bigdecimals.BigDecimalAmountConverter;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActPositionsMultiSelectionPopupManager {

    TransshipmentActService service;
    ResourceBundle applicationBundle;
    InventoryPositionDataConverter inventoryPositionDataConverter;

    @Getter
    List<ColumnModel> columns = new ArrayList<>();

    @PostConstruct
    void init() {
        buildColumns();
    }

    private void buildColumns() {
        BigDecimalAmountConverter amountConverter = new BigDecimalAmountConverter();

        columns.add(ColumnModel.builder()
                .header(applicationBundle.getString("producer"))
                .property(Fields.producer)
                .build());

        columns.add(ColumnModel.builder()
                .header(applicationBundle.getString("vehicleNumber"))
                .property(Fields.vehicleNumber)
                .build());

        columns.add(ColumnModel.builder()
                .header(applicationBundle.getString("waybillNumber"))
                .property(Fields.waybillNumber)
                .build());

        columns.add(ColumnModel.builder()
                .header(applicationBundle.getString("shipmentDate"))
                .property(Fields.shipmentDate)
                .styleClass("date")
                .build());

        columns.add(ColumnModel.builder()
                .header(applicationBundle.getString("surplus"))
                .property(Fields.inventoryPositionData)
                .converter(inventoryPositionDataConverter)
                .build());

        columns.add(ColumnModel.builder()
                .header(applicationBundle.getString("documentNumber"))
                .property(Fields.documentNumber)
                .build());

        columns.add(ColumnModel.builder()
                .header(applicationBundle.getString("massNet") + ", " + applicationBundle.getString("tonnShort"))
                .property(Fields.value)
                .styleClass("amount")
                .converter(amountConverter)
                .build());

        columns.add(ColumnModel.builder()
                .header(applicationBundle.getString("deviationOrRemainder") + ", "
                        + applicationBundle.getString("tonnShort"))
                .property(Fields.deviationOrRemainder)
                .styleClass("amount")
                .converter(amountConverter)
                .build());
    }

    public List<TransshipmentActPositionDataDto> search(
            @NonNull TransshipmentActPositionSearchCriteria searchCriteria) {

        return service.getPositionsData(searchCriteria);
    }

    public void processSavedPositions(InventoryPositionDto inventoryPosition,
                                      List<TransshipmentActPositionDataDto> positions) {

        Set<UUID> positionIds = positions.stream()
                .map(TransshipmentActPositionDataDto::getId)
                .collect(Collectors.toSet());

        Map<UUID, TransshipmentActPositionDto> storedPositions = service.getPositionsForShortages(positionIds)
                .stream()
                .collect(Collectors.toMap(TransshipmentActPositionDto::getId, Function.identity()));

        positions.stream()
                .map(p -> {
                    BigDecimal value = p.getDeviationOrRemainder() != null
                            ? p.getDeviationOrRemainder()
                            : p.getValue();

                    return ShortageAllocationDto.builder()
                            .id(UUID.randomUUID())
                            .transshipmentActPosition(storedPositions.get(p.getId()))
                            .value(value)
                            .build();
                })
                .forEach(inventoryPosition.getShortageAllocations()::add);
    }
}
