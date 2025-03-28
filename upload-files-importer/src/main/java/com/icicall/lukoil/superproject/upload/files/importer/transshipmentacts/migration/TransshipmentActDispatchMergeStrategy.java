package com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts.migration;

import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceService;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.shipments.Shipments;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypes;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActMigrationDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.ShipmentFilter;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.enums.TransportationType;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActType;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import com.icicall.lukoil.superproject.upload.files.importer.impl.DtoMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.data.util.Optionals;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL_PRODUCT;
import static com.icicall.lukoil.superproject.common.web.cargomovement.Operation.DISPATCH;
import static com.icicall.lukoil.superproject.common.web.cargomovement.Operation.RECEIPT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class TransshipmentActDispatchMergeStrategy
        implements DtoMergeStrategy<Collection<TransshipmentActMigrationDto>, TransshipmentAct> {
    ResourceBundle filesImporterMessagesBundle;
    ShipmentConditionService shipmentConditionService;
    MaterialTechnicalResourceService mtrService;
    UomService uomService;
    Shipments shipments;
    TankerService tankerService;
    TransshipmentActService transshipmentActService;
    TransshipmentActTypes transshipmentActTypes;
    RouteNodeService routeNodeService;
    ShippingDocumentService shippingDocumentService;
    TransportHubService transportHubService;

    @Override
    public void merge(Collection<TransshipmentActMigrationDto> dtos,
                      TransshipmentAct entity,
                      UploadResult.Builder<TransshipmentAct> status) {
        TransshipmentActMigrationDto actDto = dtos.stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Empty uploads"));

        String number = actDto.getDrainActNumber();
        if (!StringUtils.hasText(number)) {
            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    TransshipmentActMigrationDto.Fields.drainActNumber,
                    number,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), number));
            return;
        }
        entity.setNumber(number);

        if (!StringUtils.hasText(actDto.getDrainActDate())) {
            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    TransshipmentActMigrationDto.Fields.drainActDate,
                    actDto.getDrainActDate(),
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), actDto.getDrainActDate()));
            return;
        }
        entity.setDate(ConversionUtils.convertUploadedToDate(actDto.getDrainActDate()));

        Optional<ShipmentCondition> foundShipmentCondition = Optional.ofNullable(actDto.getShipmentConditionCode())
                .map(String::trim)
                .flatMap(shipmentConditionService::findByCode);
        if (foundShipmentCondition.isPresent()) {
            entity.setShipmentCondition(foundShipmentCondition.get());
        } else {
            status.addError(UploadResult.Category.MISSING_ENTITY,
                    TransshipmentActMigrationDto.Fields.shipmentConditionCode,
                    actDto.getShipmentConditionCode(),
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                            actDto.getShipmentConditionCode()));
            return;
        }

        entity.setCargoType(CargoType.OIL_PRODUCT);

        Optional<MaterialTechnicalResource> foundMaterial =
                Optional.ofNullable(actDto.getMaterialCode())
                        .map(String::trim)
                        .map(ConversionUtils::trimLeadingZeros)
                        .flatMap(mtrService::findByCode);
        if (foundMaterial.isPresent()) {
            entity.setMaterial(foundMaterial.get());
        } else {
            status.addError(UploadResult.Category.MISSING_ENTITY,
                    TransshipmentActMigrationDto.Fields.materialCode,
                    actDto.getMaterialCode(),
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), actDto.getMaterialCode()));
        }

        entity.setActType(resolveTransshipmentActType(entity.getShipmentCondition()));
        entity.setOperation(Operation.DISPATCH);

        Optional<RouteNode> foundTransshipmentPoint = Optional.ofNullable(actDto.getTransshipmentPointCode())
                .map(String::trim)
                .flatMap(routeNodeService::findByCode);

        if (foundTransshipmentPoint.isPresent()) {
            RouteNode routeNode = foundTransshipmentPoint.get();
            entity.setTransshipmentPoint(routeNode);
        } else {
            status.addError(UploadResult.Category.MISSING_ENTITY,
                    TransshipmentActMigrationDto.Fields.transshipmentPointCode,
                    actDto.getTransshipmentPointCode(),
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                            actDto.getTransshipmentPointCode()));
        }

        Optional<RouteNode> foundDestinationPoint = Optional.ofNullable(actDto.getDestinationPortCode())
                .map(String::trim)
                .flatMap(routeNodeService::findByCode);

        if (foundDestinationPoint.isPresent()) {
            RouteNode routeNode = foundDestinationPoint.get();
            entity.setDestinationPoint(routeNode);
        } else if (StringUtils.hasText(actDto.getDestinationPortCode())) {
            status.addError(UploadResult.Category.MISSING_ENTITY,
                    TransshipmentActMigrationDto.Fields.destinationPortCode,
                    actDto.getDestinationPortCode(),
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                            actDto.getDestinationPortCode()));
        }

        if (entity.getShipmentCondition().getTransportationType() == TransportationType.WATER) {
            Optional<Tanker> foundTanker = findTanker(actDto);
            if (foundTanker.isPresent()) {
                entity.setTanker(foundTanker.get());
            } else {
                status.addError(UploadResult.Category.MISSING_ENTITY,
                        TransshipmentActMigrationDto.Fields.vehicleNumber,
                        actDto.getVehicleNumber(),
                        format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                                actDto.getVehicleNumber()));
            }
        } else {
            entity.setVehicleNumber(actDto.getVehicleNumber());
        }

        Optional<Uom> foundUom = uomService.findByCode(actDto.getUomCode());
        if (foundUom.isEmpty()) {
            status.addError(UploadResult.Category.MISSING_ENTITY,
                    TransshipmentActMigrationDto.Fields.uomCode,
                    actDto.getUomCode(),
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                            actDto.getUomCode()));
            return;
        }
        final Uom uom = foundUom.get();

        Collection<TransshipmentActPosition> positions = dtos.stream()
                .map(p -> {
                    Optional<Shipment> shipment = shipments.find(ShipmentSearchCriteria.builder()
                                .code(p.getShipmentCode())
                                .build())
                            .stream()
                            .findFirst();
                    if (shipment.isPresent()) {
                        TransshipmentActPosition position = new TransshipmentActPosition();
                        position.setShipment(shipment.get());
                        position.setAmount(
                                new Amount(ConversionUtils.convertToExistBigDecimal(p.getDrainAmount()), uom));

                        //TODO: replace with plan batches search
                        if (StringUtils.hasText(p.getRouteTelegram())) {
                            Optional<ShippingDocument> foundShippingDocument =
                                    shippingDocumentService.find(ShippingDocumentSearchCriteria.builder()
                                            .routeTelegramNumber(p.getRouteTelegram().strip())
                                            .routeTelegramPeriod(Year.from(entity.getDate()))
                                            .onlyActive(true)
                                            .build());
                            if (foundShippingDocument.isPresent()) {
                                position.setPlanBatch(foundShippingDocument.get().getPlanBatch());
                            } else {
                                status.addError(UploadResult.Category.MISSING_ENTITY,
                                        TransshipmentActMigrationDto.Fields.routeTelegram,
                                        actDto.getRouteTelegram(),
                                        format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                                                p.getRouteTelegram()));
                            }
                        }

                        if (StringUtils.hasText(p.getCustomsCargoDeclaration())) {
                            position.setCustomsCargoDeclaration(p.getCustomsCargoDeclaration());
                        }

                        if (!StringUtils.hasText(p.getLoadingActNumber())) {
                            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                                    TransshipmentActMigrationDto.Fields.loadingActNumber,
                                    p.getLoadingActNumber(),
                                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
                        }

                        if (!StringUtils.hasText(p.getLoadingActDate())) {
                            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                                    TransshipmentActMigrationDto.Fields.loadingActDate,
                                    p.getLoadingActDate(),
                                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
                        }

                        if (StringUtils.hasText(p.getLoadingActNumber())
                                && StringUtils.hasText(p.getLoadingActDate())) {
                            LocalDate parsed = ConversionUtils.convertUploadedToDate(p.getLoadingActDate());

                            Optional<TransshipmentAct> foundPreviousAct =
                                    transshipmentActService.find(TransshipmentActSearchCriteria.builder()
                                            .number(p.getLoadingActNumber().strip())
                                            .operation(mapOperation(entity.getOperation()).getNextOperation())
                                            .actDate(parsed)
                                            .cargoType(OIL_PRODUCT)
                                            .shipmentFilter(ShipmentFilter.with(p.getShipmentCode()))
                                            .destinationPointIds(resolvePreviousActDestinationPointFilter(entity))
                                            .onlyActive(true)
                                            .build());
                            if (foundPreviousAct.isPresent()) {
                                position.setPreviousTransshipmentAct(foundPreviousAct.get());
                            } else {
                                status.addError(UploadResult.Category.MISSING_ENTITY,
                                        "previousActNumber",
                                        p.getLoadingActNumber(),
                                        format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                                                p.getLoadingActNumber()));
                            }
                        }
                        return position;
                    }
                    status.addError(UploadResult.Category.MISSING_ENTITY,
                            TransshipmentActMigrationDto.Fields.shipmentCode,
                            p.getShipmentCode(),
                            format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), p.getShipmentCode()));
                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        entity.setPositions(positions);

        BigDecimal amount = entity.getPositions()
                .stream()
                .map(TransshipmentActPosition::getAmount)
                .map(Amount::getValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        entity.setAmount(new Amount(amount, uom));
        entity.setApproval(new Approval());
        checkExistedAct(entity, status);
    }

    private TransshipmentActType resolveTransshipmentActType(ShipmentCondition shipmentCondition) {
        val shipmentConditionFilter = ShipmentConditionDto.builder()
                .id(shipmentCondition.getId())
                .code(shipmentCondition.getCode())
                .build();

        val searchCriteria = TransshipmentActTypeSearchCriteria.builder()
                .actionType(ActionType.DISPATCH)
                .shipmentCondition(shipmentConditionFilter)
                .outside(false)
                .build();

        return transshipmentActTypes.getAll(searchCriteria)
                .stream()
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException(
                        String.format("No act type found with action type %s and shipment condition %s",
                                ActionType.DISPATCH,
                                shipmentCondition.getCode())));
    }

    private Optional<Tanker> findTanker(TransshipmentActUploadDto dto) {
        if (StringUtils.hasText(dto.getVehicleNumber())) {

            String code = dto.getVehicleNumber();

            return Optionals.firstNonEmpty(() -> findTankerById(code),
                    () -> findTankerByImo(code));
        }
        return Optional.empty();
    }

    private Optional<Tanker> findTankerById(String code) {
        try {
            return tankerService.find(TankerSearchCriteria.builder()
                    .id(Integer.parseInt(code))
                    .build());
        } catch (NumberFormatException e) {
            log.error("Code {} can't be used as tanker id", code);
            return Optional.empty();
        }
    }

    private Optional<Tanker> findTankerByImo(String code) {
        return tankerService.find(TankerSearchCriteria.builder()
                .imo(code)
                .build());
    }

    private Collection<UUID> resolvePreviousActDestinationPointFilter(TransshipmentAct currentAct) {
        return transportHubService.findAllTransshipmentUnitsFor(
                        currentAct.getTransshipmentPoint(), currentAct.getCargoType())
                .stream()
                .map(RouteNode::getId)
                .collect(Collectors.toList());
    }

    private void checkExistedAct(TransshipmentAct transshipmentAct, UploadResult.Builder<TransshipmentAct> status) {
        transshipmentActService.find(TransshipmentActSearchCriteria.builder()
                        .number(transshipmentAct.getNumber())
                        .operation(mapOperation(transshipmentAct.getOperation()))
                        .actDate(transshipmentAct.getDate())
                        .actTypeId(transshipmentAct.getActType().getId())
                        .transshipmentPointId(transshipmentAct.getTransshipmentPoint() != null
                                ? transshipmentAct.getTransshipmentPoint().getId()
                                : null)
                        .destinationPointIds(transshipmentAct.getDestinationPoint() != null
                                ? List.of(transshipmentAct.getDestinationPoint().getId())
                                : null)
                        .cargoType(OIL_PRODUCT)
                        .shipmentConditionId(transshipmentAct.getShipmentCondition().getId())
                        .onlyActive(true)
                        .build())
                .ifPresent(existed -> {
                    if (existed.getApproval() != null
                            && existed.getApproval().getStatus() == Approval.Status.APPROVED) {
                        status.addError(UploadResult.Category.ENTITY_MISMATCH_STATE,
                                "actNumber",
                                transshipmentAct.getNumber(),
                                "Already existed approved act " + existed.getId());
                    } else {
                        transshipmentAct.setId(existed.getId());
                        transshipmentAct.setLastChangeTimestamp(existed.getLastChangeTimestamp());
                        transshipmentAct.setApproval(existed.getApproval());
                        transshipmentAct.setAdditionalDocuments(existed.getAdditionalDocuments());
                        status.addInfo("Update already existed act " + existed.getId());
                    }
                });
    }

    private com.icicall.lukoil.superproject.common.web.cargomovement.Operation mapOperation(Operation operation) {
        if (operation == Operation.RECEIPT) {
            return RECEIPT;
        }
        if (operation == Operation.DISPATCH) {
            return DISPATCH;
        }
        return null;
    }
}
