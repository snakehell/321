package com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status.Builder;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceService;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypes;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.enums.TransportationType;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActType;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.RAILWAY;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL_PRODUCT;
import static com.icicall.lukoil.superproject.common.web.cargomovement.Operation.DISPATCH;
import static com.icicall.lukoil.superproject.common.web.cargomovement.Operation.RECEIPT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.ALREADY_EXISTS_APPROVED_TRANSSHIPMENT_ACT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.SHIPMENT_ALREADY_RECEIVED;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UPDATE_ALREADY_EXISTED_TRANSSHIPMENT_ACT;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class TransshipmentActDataMergeStrategy
        implements DtoMergeStrategy<Collection<TransshipmentActUploadDto>, TransshipmentAct> {
    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    ResourceBundle filesImporterMessagesBundle;
    ShipmentConditionService shipmentConditionService;
    MaterialTechnicalResourceService mtrService;
    UomService uomService;
    ShipmentService shipmentService;
    TankerService tankerService;
    TransshipmentActService transshipmentActService;
    TransshipmentActTypes transshipmentActTypes;
    TransportHubService transportHubService;
    TankerloadService tankerloadService;
    RouteNodeService routeNodeService;

    @Override
    public void merge(Collection<TransshipmentActUploadDto> dtos,
                      TransshipmentAct entity,
                      Builder<TransshipmentAct> status) {
        TransshipmentActUploadDto transshipmentActUploadDto = dtos.stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Empty uploads"));

        String number = extractActNumber(entity.getOperation(), transshipmentActUploadDto);
        if (!StringUtils.hasText(number)) {
            status.addValidationError(TransshipmentActUploadDto.Fields.drainActNumber,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), number));
            return;
        }
        entity.setNumber(number);

        LocalDate actDate = extractActDate(entity.getOperation(), transshipmentActUploadDto);

        if (actDate == null) {
            status.addValidationError(TransshipmentActUploadDto.Fields.drainActDate,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), actDate));
            return;
        }
        entity.setDate(actDate);
        entity.setCargoType(CargoType.OIL_PRODUCT);

        ShipmentCondition shipmentCondition = resolveShipmentCondition(entity.getOperation());

        entity.setShipmentCondition(shipmentCondition);
        entity.setActType(resolveTransshipmentActType(shipmentCondition, entity.getOperation()));

        fillTanker(entity, transshipmentActUploadDto);

        Optional<Uom> foundUom = uomService.findByCode(KsssCodeConstants.Uom.TON);
        if (foundUom.isEmpty()) {
            status.addValidationError("uomCode",
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                            KsssCodeConstants.Uom.TON));
            return;
        }
        final Uom uom = foundUom.get();
        val railwayShipmentConditionFilter = shipmentConditionService.getByCode(RAILWAY);

        Collection<TransshipmentActPosition> positions = dtos.stream()
                .map(p -> {
                    Optional<Shipment> shipment = shipmentService.find(ShipmentSearchCriteria.builder()
                            .shippingDocumentNumber(p.getWaybillNumber())
                            .vehicleNumber(p.getVehicleNumber())
                            .shipmentDateTill(entity.getDate())
                            .shipmentCondition(railwayShipmentConditionFilter)
                            .build());
                    if (shipment.isPresent()) {
                        TransshipmentActPosition position = new TransshipmentActPosition();
                        position.setShipment(shipment.get());
                        position.setAmount(new Amount(extractAmount(entity.getOperation(), p), uom));
                        position.setCustomsCargoDeclaration(extractCustomsCargoDeclaration(p, position.getShipment()));

                        UUID transshipmentPointFilter = position.getShipment().getDestinationStation() == null
                                ? null
                                : position.getShipment().getDestinationStation().getId();

                        if (entity.getOperation() == Operation.DISPATCH) {
                            if (StringUtils.hasText(p.getDrainActNumber())
                                    && StringUtils.hasText(p.getDrainActDate())) {

                                Optional<TransshipmentAct> foundPreviousAct =
                                        transshipmentActService.find(TransshipmentActSearchCriteria.builder()
                                                .operation(RECEIPT)
                                                .dateTill(entity.getDate())
                                                .transshipmentPointId(transshipmentPointFilter)
                                                .cargoType(OIL_PRODUCT)
                                                .shipmentCondition(railwayShipmentConditionFilter)
                                                .shipmentCode(position.getShipment().getCode())
                                                .onlyFirstTransportLeg(true)
                                                .build());
                                if (foundPreviousAct.isPresent()) {
                                    position.setPreviousTransshipmentAct(foundPreviousAct.get());
                                } else {
                                    status.addValidationError("previousActNumber",
                                            format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                                                    p.getLoadingActNumber()));
                                }
                            } else {
                                status.addValidationError("previousActNumber",
                                        filesImporterMessagesBundle.getString(REQUIRED_FIELD));
                            }
                        } else if (entity.getOperation() == Operation.RECEIPT) {
                            Optional<TransshipmentAct> foundReceiptAct =
                                    transshipmentActService.find(TransshipmentActSearchCriteria.builder()
                                                .operation(RECEIPT)
                                                .transshipmentPointId(transshipmentPointFilter)
                                                .cargoType(OIL_PRODUCT)
                                                .shipmentCondition(railwayShipmentConditionFilter)
                                                .shipmentCode(position.getShipment().getCode())
                                                .onlyFirstTransportLeg(true)
                                                .build())
                                            .filter(found -> !Objects.equals(found.getDate(), entity.getDate())
                                                    && !Objects.equals(found.getNumber(), entity.getNumber()));
                            if (foundReceiptAct.isPresent()) {
                                TransshipmentAct found = foundReceiptAct.get();
                                status.addInfo(format(filesImporterMessagesBundle.getString(SHIPMENT_ALREADY_RECEIVED),
                                        p.getVehicleNumber(),
                                        found.getNumber(),
                                        found.getDate()));
                                return null;
                            }
                        }
                        return position;
                    }
                    status.addValidationError(TransshipmentActUploadDto.Fields.waybillNumber,
                            format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), p.getWaybillNumber()));
                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (positions.isEmpty()) {
            status.addValidationError("positions", filesImporterMessagesBundle.getString(REQUIRED_FIELD));
            return;
        }

        BigDecimal amount = positions
                .stream()
                .map(TransshipmentActPosition::getAmount)
                .map(Amount::getValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        entity.setAmount(new Amount(amount, uom));
        entity.setPositions(positions);

        fillMaterial(entity, transshipmentActUploadDto, status);
        fillRouteNodes(entity, transshipmentActUploadDto);
        fillTankerloadPosition(entity);

        entity.setApproval(new Approval());
        checkExistedAct(entity, status);
    }

    private BigDecimal extractAmount(Operation operation, TransshipmentActUploadDto dto) {
        if (operation == Operation.RECEIPT) {
            return ConversionUtils.convertToExistBigDecimal(dto.getDrainAmount());
        } else {
            return ConversionUtils.convertToExistBigDecimal(dto.getLoadingAmount());
        }
    }

    private String extractActNumber(Operation operation, TransshipmentActUploadDto dto) {
        if (operation == Operation.RECEIPT) {
            return dto.getDrainActNumber();
        }
        return extractConsignmentNumber(dto);
    }

    private String extractTankerName(TransshipmentActUploadDto dto) {
        int idx = dto.getLoadingVehicleNumber().lastIndexOf("(");
        return (idx > 0)
                ? dto.getLoadingVehicleNumber().substring(0, idx).trim().toUpperCase()
                : dto.getLoadingVehicleNumber().toUpperCase();
    }

    private String extractConsignmentNumber(TransshipmentActUploadDto dto) {
        int idx = dto.getLoadingVehicleNumber().lastIndexOf("(");
        String consignmentNumber = idx > 0
                ? dto.getLoadingVehicleNumber().substring(idx + 1)
                : "";

        idx = consignmentNumber.indexOf(")");
        consignmentNumber = idx > 0
                ? consignmentNumber.substring(0, idx).trim()
                : consignmentNumber.trim();
        consignmentNumber = StringUtils.hasText(consignmentNumber)
                ? consignmentNumber
                : "1";
        return consignmentNumber;
    }

    private LocalDate extractActDate(Operation operation, TransshipmentActUploadDto dto) {
        String date = operation == Operation.RECEIPT
                ? dto.getDrainActDate()
                : dto.getLoadingActDate();
        return parse(date);
    }

    private String extractCustomsCargoDeclaration(TransshipmentActUploadDto dto, Shipment shipment) {
        return Optionals.firstNonEmpty(
                () -> Optional.ofNullable(dto.getCustomsCargoDeclaration())
                        .map(String::strip)
                        .filter(StringUtils::hasText),
                () -> Optional.ofNullable(shipment.getCcd())
                        .map(String::strip)
                        .filter(StringUtils::hasText))
            .orElse(null);
    }

    private LocalDate parse(String date) {
        LocalDate parsed = tryParse(date);
        if (parsed == null) {
            parsed = tryExcelParse(date);
        }
        return parsed;
    }

    private LocalDate tryParse(String date) {
        LocalDate result = null;
        try {
            result = ConversionUtils.convertToLocalDate(date, dateFormatter).orElse(null);
        } catch (Exception e) {
            log.warn("Wrong date format");
        }
        return result;
    }

    private LocalDate tryExcelParse(String date) {
        return LocalDate.from(LocalDateTime.parse(date));
    }

    private ShipmentCondition resolveShipmentCondition(Operation operation) {
        if (operation == Operation.RECEIPT) {
            return shipmentConditionService.findByCode(RAILWAY).get();
        } else {
            return shipmentConditionService.findByCode(SEA).get();
        }
    }

    private void fillMaterial(TransshipmentAct entity,
                              TransshipmentActUploadDto dto,
                              Builder<TransshipmentAct> status) {
        Optional<MaterialTechnicalResource> foundMaterial =
                Optional.ofNullable(dto.getMaterialCode())
                        .map(String::strip)
                        .flatMap(mtrService::findByCode);
        if (foundMaterial.isPresent()) {
            entity.setMaterial(foundMaterial.get());
        } else if (StringUtils.hasText(dto.getMaterialCode())) {
            status.addValidationError(TransshipmentActUploadDto.Fields.materialCode,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                            dto.getMaterialCode()));
        } else {
            Shipment shipment = entity.getPositions()
                    .stream()
                    .map(TransshipmentActPosition::getShipment)
                    .filter(Objects::nonNull)
                    .findFirst()
                    .get();

            entity.setMaterial(shipment.getMaterialTechnicalResource());
        }
    }

    private void fillRouteNodes(TransshipmentAct entity,
                                TransshipmentActUploadDto dto) {
        Shipment shipment = entity.getPositions()
                .stream()
                .map(TransshipmentActPosition::getShipment)
                .filter(Objects::nonNull)
                .findFirst()
                .get();

        if (entity.getOperation() == Operation.RECEIPT) {
            entity.setTransshipmentPoint(shipment.getDestinationStation());
            entity.setDestinationPoint(shipment.getDestinationStation());
        } else {
            if (shipment.getDestinationStation() != null) {
                RouteNode routeNode = transportHubService.findTransshipmentUnitFor(shipment.getDestinationStation(),
                                entity.getShipmentCondition().getCode(),
                                CargoType.OIL_PRODUCT)
                        .orElseGet(shipment::getDestinationStation);
                entity.setTransshipmentPoint(routeNode);
            }

            if (StringUtils.hasText(dto.getDestinationPortCode())) {
                RouteNodeSearchCriteria searchCriteria = RouteNodeSearchCriteria.builder()
                        .transportationType(TransportationType.WATER)
                        .name(dto.getDestinationPortCode())
                        .onlyActive(true)
                        .build();

                routeNodeService.find(searchCriteria)
                        .ifPresent(entity::setDestinationPoint);
            }
        }
    }

    private void fillTanker(TransshipmentAct entity, TransshipmentActUploadDto dto) {
        if (entity.getOperation() == Operation.DISPATCH) {
            Optional.ofNullable(extractTankerName(dto))
                    .map(t -> TankerSearchCriteria.builder().name(t).build())
                    .flatMap(tankerService::find)
                    .ifPresent(entity::setTanker);
        }
    }

    private void fillTankerloadPosition(TransshipmentAct entity) {
        if (SEA.equals(entity.getShipmentCondition().getCode())) {
            tankerloadService.findTankerloadPosition(entity)
                    .ifPresent(tp -> entity.getPositions()
                            .forEach(pos -> pos.setTankerloadPosition(tp)));
        }
    }

    private void checkExistedAct(TransshipmentAct transshipmentAct, Builder<TransshipmentAct> status) {
        transshipmentActService.find(TransshipmentActSearchCriteria.builder()
                        .number(transshipmentAct.getNumber())
                        .operation(mapOperation(transshipmentAct.getOperation()))
                        .actDate(transshipmentAct.getDate())
                        .actType(TransshipmentActTypeDto.builder()
                                .id(transshipmentAct.getActType().getId())
                                .build())
                        .transshipmentPointId(transshipmentAct.getTransshipmentPoint() != null
                                ? transshipmentAct.getTransshipmentPoint().getId()
                                : null)
                        .destinationPointIds(transshipmentAct.getDestinationPoint() != null
                                ? List.of(transshipmentAct.getDestinationPoint().getId())
                                : null)
                        .cargoType(OIL_PRODUCT)
                        .shipmentCondition(ShipmentConditionDto.builder()
                                .id(transshipmentAct.getShipmentCondition().getId())
                                .code(transshipmentAct.getShipmentCondition().getCode())
                                .build())
                        .build())
                .ifPresent(existed -> {
                    if (existed.getApproval() != null
                            && existed.getApproval().getStatus() == Approval.Status.APPROVED) {
                        status.addValidationError("actNumber",
                                format(filesImporterMessagesBundle.getString(ALREADY_EXISTS_APPROVED_TRANSSHIPMENT_ACT),
                                        existed.getNumber(),
                                        existed.getDate(),
                                        existed.getId()));
                    } else {
                        transshipmentAct.setId(existed.getId());
                        transshipmentAct.setLastChangeTimestamp(existed.getLastChangeTimestamp());
                        transshipmentAct.setApproval(existed.getApproval());
                        transshipmentAct.setAdditionalDocuments(existed.getAdditionalDocuments());
                        status.addInfo(
                                format(filesImporterMessagesBundle.getString(UPDATE_ALREADY_EXISTED_TRANSSHIPMENT_ACT),
                                        existed.getNumber(),
                                        existed.getDate(),
                                        existed.getId()));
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

    private TransshipmentActType resolveTransshipmentActType(ShipmentCondition shipmentCondition,
                                                             Operation operation) {
        val shipmentConditionFilter = ShipmentConditionDto.builder()
                .id(shipmentCondition.getId())
                .code(shipmentCondition.getCode())
                .build();

        ActionType actionType = operation == Operation.RECEIPT
                ? ActionType.RECEIPT
                : ActionType.DISPATCH;

        val searchCriteria = TransshipmentActTypeSearchCriteria.builder()
                .actionType(actionType)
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
}
