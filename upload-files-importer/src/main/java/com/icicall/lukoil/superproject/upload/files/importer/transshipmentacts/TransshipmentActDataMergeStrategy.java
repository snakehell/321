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
import com.icicall.lukoil.superproject.application.utils.Constants;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto.Fields;
import com.icicall.lukoil.superproject.common.utils.UomUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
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
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.AdditionalDocument;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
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
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL_PRODUCT;
import static com.icicall.lukoil.superproject.common.web.cargomovement.Operation.DISPATCH;
import static com.icicall.lukoil.superproject.common.web.cargomovement.Operation.RECEIPT;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.AdditionalDocumentType.CARGO_MANIFEST_STAMP_DATE;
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

        entity.setCargoType(CargoType.OIL_PRODUCT);

        fillActNumber(entity, transshipmentActUploadDto, status);
        fillActDate(entity, transshipmentActUploadDto, status);
        fillShipmentCondition(entity, transshipmentActUploadDto, status);
        fillTransshipmentActType(entity, status);
        fillTanker(entity, transshipmentActUploadDto);

        Optional<Uom> foundUom = Optional.ofNullable(transshipmentActUploadDto.getUomCode())
                .map(String::strip)
                .flatMap(uomService::findByCode);
        if (foundUom.isEmpty()) {
            status.addValidationError(Fields.uomCode, filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        }

        Optional<UUID> foundShipmentCondition =
                Optional.ofNullable(transshipmentActUploadDto.getShipmentConditionCode())
                        .map(String::strip)
                        .flatMap(shipmentConditionService::findByCode)
                        .map(ShipmentCondition::getId);
        if (foundShipmentCondition.isEmpty()) {
            status.addValidationError(Fields.shipmentConditionCode,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        }

        if (status.hasErrors()) {
            return;
        }

        final Uom uom = foundUom.get();
        final Uom tonUom = uomService.findByCode(KsssCodeConstants.Uom.TON).get();

        final BigDecimal conversionRate = UomUtils.getConversionRate(uom.getCode(), tonUom.getCode());
        final UUID railwayShipmentConditionFilter = foundShipmentCondition.get();

        Collection<TransshipmentActPosition> positions = dtos.stream()
                .map(p -> {
                    Optional<Shipment> shipment = shipmentService.find(ShipmentSearchCriteria.builder()
                            .shippingDocumentNumber(p.getWaybillNumber())
                            .vehicleNumber(p.getVehicleNumber())
                            .shipmentDateTill(entity.getDate())
                            .shipmentConditionId(railwayShipmentConditionFilter)
                            .build());
                    if (shipment.isPresent()) {
                        Operation operation = entity.getOperation();

                        TransshipmentActPosition position = new TransshipmentActPosition();
                        position.setShipment(shipment.get());

                        val positionAmount = extractAmount(operation, p).multiply(conversionRate);
                        position.setAmount(new Amount(positionAmount, tonUom));

                        position.setCustomsCargoDeclaration(extractCustomsCargoDeclaration(p, position.getShipment()));
                        fillContainerNumber(operation, position, p);

                        UUID transshipmentPointFilter = position.getShipment().getDestinationStation() == null
                                ? null
                                : position.getShipment().getDestinationStation().getId();

                        if (operation == Operation.DISPATCH) {
                            if (StringUtils.hasText(p.getDrainActNumber())
                                    && StringUtils.hasText(p.getDrainActDate())) {

                                Optional<TransshipmentAct> foundPreviousAct =
                                        transshipmentActService.find(TransshipmentActSearchCriteria.builder()
                                                .operation(RECEIPT)
                                                .dateTill(entity.getDate())
                                                .transshipmentPointId(transshipmentPointFilter)
                                                .cargoType(OIL_PRODUCT)
                                                .shipmentConditionId(railwayShipmentConditionFilter)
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
                        } else if (operation == Operation.RECEIPT) {
                            Optional<TransshipmentAct> foundReceiptAct =
                                    transshipmentActService.find(TransshipmentActSearchCriteria.builder()
                                                .operation(RECEIPT)
                                                .transshipmentPointId(transshipmentPointFilter)
                                                .cargoType(OIL_PRODUCT)
                                                .shipmentConditionId(railwayShipmentConditionFilter)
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
                    status.addValidationError(Fields.waybillNumber,
                            format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), p.getWaybillNumber()));
                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (positions.isEmpty()) {
            status.addValidationError("positions", filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        }

        if (status.hasErrors()) {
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
        fillDocumentValue(entity, transshipmentActUploadDto, conversionRate);
        fillAdditionalDocuments(entity, transshipmentActUploadDto);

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

    //TODO: try replace with regexp?
    private String extractTankerName(TransshipmentActUploadDto dto) {
        if (StringUtils.hasText(dto.getLoadingVehicleNumber())) {
            return dto.getLoadingVehicleNumber().strip();
        }

        int idx = dto.getLoadingActNumberData().lastIndexOf("(");
        return (idx > 0)
                ? dto.getLoadingActNumberData().substring(0, idx).trim().toUpperCase()
                : dto.getLoadingActNumberData().toUpperCase();
    }

    private String extractLoadingActNumber(TransshipmentActUploadDto dto) {
        if (StringUtils.hasText(dto.getLoadingActNumber())) {
            return dto.getLoadingActNumber();
        }
        return extractConsignmentNumber(dto);
    }

    //TODO: try replace with regexp?
    private String extractConsignmentNumber(TransshipmentActUploadDto dto) {
        int idx = dto.getLoadingActNumberData().lastIndexOf("(");
        String consignmentNumber = idx > 0
                ? dto.getLoadingActNumberData().substring(idx + 1)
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

    private void fillActNumber(TransshipmentAct entity,
                               TransshipmentActUploadDto dto,
                               Builder<TransshipmentAct> status) {
        String number;
        String fieldName;

        if (entity.getOperation() == Operation.RECEIPT) {
            number = dto.getDrainActNumber();
            fieldName = Fields.drainActNumber;
        } else {
            number = extractLoadingActNumber(dto);
            fieldName = Fields.loadingActNumber;
        }

        if (StringUtils.hasText(number)) {
            entity.setNumber(number.strip());
        } else {
            status.addValidationError(fieldName, filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        }
    }

    private void fillActDate(TransshipmentAct entity,
                             TransshipmentActUploadDto dto,
                             Builder<TransshipmentAct> status) {
        String date;
        String fieldName;

        if (entity.getOperation() == Operation.RECEIPT) {
            date = dto.getDrainActDate();
            fieldName = Fields.drainActDate;
        } else {
            date = dto.getLoadingActDate();
            fieldName = Fields.loadingActDate;
        }

        LocalDate actDate = parse(date);

        if (actDate != null) {
            entity.setDate(actDate);
        } else {
            status.addValidationError(fieldName, filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        }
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

    private void fillShipmentCondition(TransshipmentAct entity,
                                       TransshipmentActUploadDto dto,
                                       Builder<TransshipmentAct> status) {
        String code;
        String fieldName;

        if (entity.getOperation() == Operation.RECEIPT) {
            code = dto.getDrainShipmentConditionCode();
            fieldName = Fields.drainShipmentConditionCode;
        } else {
            code = dto.getLoadingShipmentConditionCode();
            fieldName = Fields.loadingShipmentConditionCode;
        }

        val foundShipmentCondition = Optional.ofNullable(code)
                .map(String::strip)
                .flatMap(shipmentConditionService::findByCode);
        if (foundShipmentCondition.isPresent()) {
            entity.setShipmentCondition(foundShipmentCondition.get());
        } else {
            status.addValidationError(fieldName,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        }
    }

    private void fillTransshipmentActType(TransshipmentAct entity,
                                          Builder<TransshipmentAct> status) {
        if (entity.getShipmentCondition() == null) {
            return;
        }

        ShipmentCondition shipmentCondition = entity.getShipmentCondition();

        val shipmentConditionFilter = ShipmentConditionDto.builder()
                .id(shipmentCondition.getId())
                .code(shipmentCondition.getCode())
                .build();

        ActionType actionType = entity.getOperation() == Operation.RECEIPT
                ? ActionType.RECEIPT
                : ActionType.DISPATCH;

        val searchCriteria = TransshipmentActTypeSearchCriteria.builder()
                .actionType(actionType)
                .shipmentCondition(shipmentConditionFilter)
                .outside(false)
                .build();

        val foundTransshipmentActType = transshipmentActTypes.find(searchCriteria);
        if (foundTransshipmentActType.isPresent()) {
            entity.setActType(foundTransshipmentActType.get());
        } else {
            status.addValidationError("transshipmentActType",
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                            String.format("shipmentCondition - %s, action type - %s",
                                    shipmentCondition.getCode(),
                                    actionType.name())));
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
            status.addValidationError(Fields.materialCode,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getMaterialCode()));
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
        if (entity.getOperation() == Operation.DISPATCH && SEA.equals(entity.getShipmentCondition().getCode())) {
            Optional.ofNullable(extractTankerName(dto))
                    .map(t -> TankerSearchCriteria.builder().name(t).build())
                    .flatMap(tankerService::find)
                    .ifPresent(entity::setTanker);
        }
    }

    private void fillTankerloadPosition(TransshipmentAct entity) {
        if (entity.getOperation() == Operation.DISPATCH && SEA.equals(entity.getShipmentCondition().getCode())) {
            tankerloadService.findTankerloadPosition(entity)
                    .ifPresent(tp -> entity.getPositions()
                            .forEach(pos -> pos.setTankerloadPosition(tp)));
        }
    }

    private void fillAdditionalDocuments(TransshipmentAct entity, TransshipmentActUploadDto dto) {
        if (entity.getOperation() == Operation.DISPATCH
                && SEA.equals(entity.getShipmentCondition().getCode())
                && StringUtils.hasText(dto.getCargoManifestStampDate())) {

            LocalDate date = parse(dto.getCargoManifestStampDate());

            AdditionalDocument cargoManiestStampDate = new AdditionalDocument();
            cargoManiestStampDate.setType(CARGO_MANIFEST_STAMP_DATE);
            cargoManiestStampDate.setStampDate(date);
            cargoManiestStampDate.setDate(date);

            //TODO: refactor!
            cargoManiestStampDate.setNumber(Constants.WITHOUT_NUMBER);

            entity.setAdditionalDocuments(List.of(cargoManiestStampDate));
        }
    }

    private void fillDocumentValue(TransshipmentAct entity,
                                   TransshipmentActUploadDto dto,
                                   BigDecimal conversionRate) {
        if (StringUtils.hasText(dto.getLoadingAmountTotal())) {
            entity.setDocumentValue(
                    ConversionUtils.convertToExistBigDecimal(dto.getLoadingAmountTotal()).multiply(conversionRate));
        }
    }

    private void fillContainerNumber(Operation operation,
                                     TransshipmentActPosition position,
                                     TransshipmentActUploadDto dto) {
        if (operation == Operation.DISPATCH && StringUtils.hasText(dto.getLoadingContainerNumber())) {
            position.setContainerNumber(dto.getLoadingContainerNumber().strip());
        }
    }

    private void checkExistedAct(TransshipmentAct transshipmentAct, Builder<TransshipmentAct> status) {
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
}
