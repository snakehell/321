package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.application.inspectorpermissions.InspectorPermissionsService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.ShipmentFilter;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.function.Consumer;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL_PRODUCT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.THERE_IS_NO_NOMINATION_FOR_TANKER;
import static java.text.MessageFormat.format;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
abstract class AbstractTransshipmentActDataMerging implements TransshipmentActDataMerging {
    TransshipmentActService transshipmentActService;
    TankerloadService tankerloadService;
    //TODO: move to web
    protected ResourceBundle filesImporterMessagesBundle;
    protected TransshipmentActBuilder transshipmentActBuilder;
    protected InspectorPermissionsService inspectorPermissionsService;
    protected TransportHubService transportHubService;

    protected boolean isDuplicate(ConvertedData convertedData, Set<ConvertedData> verifier) {
        val dto = convertedData.getDto();

        boolean duplicate = verifier.stream()
                .map(ConvertedData::getDto)
                .anyMatch(d -> d.isDuplicate(dto));

        if (!duplicate) {
            verifier.add(convertedData);
        }

        return duplicate;
    }

    protected void fillTankerloadPosition(TransshipmentActDto entity,
                                          Consumer<TankerloadPositionDto> tankerloadPositionHandler,
                                          UploadResult.Builder<TransshipmentActDto> status,
                                          String username) {
        if (entity.getOperation() == Operation.DISPATCH && SEA.equals(entity.getShipmentCondition().getCode())) {
            tankerloadService.findTankerloadPosition(entity)
                    .ifPresentOrElse(tankerloadPositionHandler,
                            () -> status.addWarning(
                                    format(filesImporterMessagesBundle.getString(THERE_IS_NO_NOMINATION_FOR_TANKER),
                                            username)));
        }
    }

    protected void addAdditionalDocumentsToAct(Collection<AdditionalDocumentDto> target,
                                               AdditionalDocumentType documentType,
                                               Collection<AdditionalDocumentDto> additionalDocuments) {
        if (!CollectionUtils.isEmpty(additionalDocuments)) {
            target.removeIf(d -> d.getType() == documentType);
            target.addAll(additionalDocuments);
        }
    }

    protected Collection<TransshipmentActDto> findExistedActs(Operation operation,
                                                              ShipmentConditionDto shipmentCondition,
                                                              TransshipmentActTypeDto actType,
                                                              RouteNodeDto transshipmentPoint,
                                                              LocalDate dateTill,
                                                              String shipmentCode,
                                                              Boolean onlyFirstTransportLeg,
                                                              String vehicleNumber,
                                                              LocalDate actDate,
                                                              String number) {
        ShipmentFilter shipmentFilter = StringUtils.hasText(shipmentCode) && onlyFirstTransportLeg != null
                ? ShipmentFilter.with(shipmentCode, onlyFirstTransportLeg)
                : null;
        return transshipmentActService.getActs(
                TransshipmentActSearchCriteria.builder()
                        .number(number)
                        .actDate(actDate)
                        .operation(operation)
                        .dateTill(dateTill)
                        .actTypeId(actType == null
                                ? null
                                : actType.getId())
                        .transshipmentPointId(transshipmentPoint == null
                                ? null
                                : transshipmentPoint.getId())
                        .cargoType(OIL_PRODUCT)
                        .shipmentConditionId(shipmentCondition == null
                                ? null
                                : shipmentCondition.getId())
                        .shipmentFilter(shipmentFilter)
                        .vehicleNumber(vehicleNumber)
                        .onlyActive(true)
                        .build());
    }

    protected AdditionalDocumentDto buildAdditionalDocument(AdditionalDocumentType documentType,
                                                            String number,
                                                            LocalDate date,
                                                            LocalDate stampDate) {
        return AdditionalDocumentDto.builder()
                .type(documentType)
                .number(number)
                .date(date)
                .stampDate(stampDate)
                .build();
    }

    protected AmountDto buildAmount(BigDecimal value, UomDto uom) {
        return AmountDto.builder()
                .value(value)
                .uom(uom)
                .build();
    }

    protected UploadAct.TransshipmentActSaved buildEmpty(UploadAct uploadAct) {
        UploadAct.TransshipmentActSaved saved = transshipmentActBuilder.build(uploadAct);
        saved = uploadAct.addSaved(saved);
        saved.addPosition(UploadAct.TransshipmentActPositionSaved.empty());
        return saved;
    }
}
