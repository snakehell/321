package com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts.migration;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status.Builder;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceService;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypes;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActMigrationDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.enums.TransportationType;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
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
import java.time.Year;
import java.time.format.DateTimeFormatter;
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
    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    ResourceBundle filesImporterMessagesBundle;
    ShipmentConditionService shipmentConditionService;
    MaterialTechnicalResourceService mtrService;
    UomService uomService;
    ShipmentService shipmentService;
    TankerService tankerService;
    TransshipmentActService transshipmentActService;
    TransshipmentActTypes transshipmentActTypes;
    RouteNodeService routeNodeService;
    TransportationOrderService transportationOrderService;
    TransportHubService transportHubService;

    @Override
    public void merge(Collection<TransshipmentActMigrationDto> dtos,
                      TransshipmentAct entity,
                      Builder<TransshipmentAct> status) {
        TransshipmentActMigrationDto actDto = dtos.stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Empty uploads"));

        String number = actDto.getDrainActNumber();
        if (!StringUtils.hasText(number)) {
            status.addValidationError("actNumber",
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), number));
            return;
        }
        entity.setNumber(number);

        if (!StringUtils.hasText(actDto.getDrainActDate())) {
            status.addValidationError("actDate",
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), actDto.getDrainActDate()));
            return;
        }
        entity.setDate(parse(actDto.getDrainActDate()));

        Optional<ShipmentCondition> foundShipmentCondition = Optional.ofNullable(actDto.getShipmentConditionCode())
                .map(String::trim)
                .flatMap(shipmentConditionService::findByCode);
        if (foundShipmentCondition.isPresent()) {
            entity.setShipmentCondition(foundShipmentCondition.get());
        } else {
            status.addValidationError("shipmentCondition",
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
            status.addValidationError("materialCode",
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
            status.addValidationError("transshipmentPointCode",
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
            status.addValidationError("transshipmentPointCode",
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                            actDto.getDestinationPortCode()));
        }

        if (StringUtils.hasText(actDto.getCustomsCargoDeclaration())) {
            entity.setCustomsCargoDeclaration(actDto.getCustomsCargoDeclaration());
        }

        if (entity.getShipmentCondition().getTransportationType() == TransportationType.WATER) {
            Optional<Tanker> foundTanker = findTanker(actDto, status);
            if (foundTanker.isPresent()) {
                entity.setTanker(foundTanker.get());
            } else {
                status.addValidationError("vehicleNumber",
                        format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                                actDto.getTransshipmentPointCode()));
            }
        } else {
            entity.setVehicleNumber(actDto.getVehicleNumber());
        }

        Optional<Uom> foundUom = uomService.findByCode(actDto.getUomCode());
        if (foundUom.isEmpty()) {
            status.addValidationError("uomCode",
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                            actDto.getUomCode()));
            return;
        }
        final Uom uom = foundUom.get();

        Collection<TransshipmentActPosition> positions = dtos.stream()
                .map(p -> {
                    Optional<Shipment> shipment = shipmentService.find(ShipmentSearchCriteria.builder()
                            .code(p.getShipmentCode())
                            .build());
                    if (shipment.isPresent()) {
                        TransshipmentActPosition position = new TransshipmentActPosition();
                        position.setShipment(shipment.get());
                        position.setAmount(
                                new Amount(ConversionUtils.convertToExistBigDecimal(p.getDrainAmount()), uom));

                        //TODO: replace with plan batches search
                        if (StringUtils.hasText(p.getRouteTelegram())) {
                            Optional<TransportationOrder> foundTransportationOrder =
                                    transportationOrderService.find(TransportationOrderSearchCriteria.builder()
                                            .routeTelegramNumber(p.getRouteTelegram().trim())
                                            .routeTelegramPeriod(Year.from(entity.getDate()))
                                            .build());
                            if (foundTransportationOrder.isPresent()) {
                                position.setPlanBatch(foundTransportationOrder.get().getPlanBatch());
                            } else {
                                status.addValidationError("routeTelegram",
                                        format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                                                p.getRouteTelegram()));
                            }
                        }

                        if (!StringUtils.hasText(p.getLoadingActNumber())
                                || !StringUtils.hasText(p.getLoadingActDate())) {
                            status.addValidationError("previousActNumber",
                                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
                        }

                        if (StringUtils.hasText(p.getLoadingActNumber())
                                && StringUtils.hasText(p.getLoadingActDate())) {
                            LocalDate parsed = parse(p.getLoadingActDate());

                            Optional<TransshipmentAct> foundPreviousAct =
                                    transshipmentActService.find(TransshipmentActSearchCriteria.builder()
                                            .number(p.getLoadingActNumber().trim())
                                            .operation(mapOperation(entity.getOperation()).getNextOperation())
                                            .actDate(parsed)
                                            .cargoType(OIL_PRODUCT)
                                            .shipmentCode(p.getShipmentCode())
                                            .destinationPointIds(resolvePreviousActDestinationPointFilter(entity))
                                            .build());
                            if (foundPreviousAct.isPresent()) {
                                position.setPreviousTransshipmentAct(foundPreviousAct.get());
                            } else {
                                status.addValidationError("previousActNumber",
                                        format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                                                p.getLoadingActNumber()));
                            }
                        }
                        return position;
                    }
                    status.addValidationError("shipmentCode",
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
            result = ConversionUtils.convertToLocalDate(date, dateFormatter)
                    .orElse(null);
        } catch (Exception e) {
            log.warn("Wrong date format");
        }
        return result;
    }

    private LocalDate tryExcelParse(String date) {
        return LocalDate.from(LocalDateTime.parse(date));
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

    private Optional<Tanker> findTanker(TransshipmentActUploadDto dto, Builder<TransshipmentAct> status) {
        if (StringUtils.hasText(dto.getVehicleNumber())) {
            try {
                Integer code = Integer.parseInt(dto.getVehicleNumber());
                return Optionals.firstNonEmpty(() -> findTankerById(code),
                        () -> findTankerByImo(code));
            } catch (NumberFormatException e) {
                status.addValidationError("vehicleNumber",
                        "Illegal tanker code " + dto.getVehicleNumber());
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    private Optional<Tanker> findTankerById(Integer code) {
        return tankerService.find(TankerSearchCriteria.builder()
                .id(code)
                .build());
    }

    private Optional<Tanker> findTankerByImo(Integer code) {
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
