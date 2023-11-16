package com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status.Builder;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.RAILWAY;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL_PRODUCT;
import static com.icicall.lukoil.superproject.common.web.cargomovement.Operation.DISPATCH;
import static com.icicall.lukoil.superproject.common.web.cargomovement.Operation.RECEIPT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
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

    @Override
    public void merge(Collection<TransshipmentActUploadDto> dtos,
                      TransshipmentAct entity,
                      Builder<TransshipmentAct> status) {
        TransshipmentActUploadDto transshipmentActUploadDto = dtos.stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Empty uploads"));

        final Uom uom = uomService.findByCode(KsssCodeConstants.Uom.TON).get();

        String number = extractActNumber(entity.getOperation(), transshipmentActUploadDto);
        if (!StringUtils.hasText(number)) {
            status.addValidationError(TransshipmentActUploadDto.Fields.drainActNumber,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), number));
            return;
        }
        entity.setNumber(number);

        LocalDate actDate = extractActDate(entity.getOperation(), transshipmentActUploadDto);

        if (!StringUtils.hasText(number)) {
            status.addValidationError(TransshipmentActUploadDto.Fields.drainActDate,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), actDate));
            return;
        }
        entity.setDate(actDate);
        entity.setCargoType(CargoType.OIL_PRODUCT);

        Optional<MaterialTechnicalResource> foundMaterial =
                Optional.ofNullable(transshipmentActUploadDto.getMaterialCode())
                .map(String::trim)
                .flatMap(mtrService::findByCode);
        if (foundMaterial.isPresent()) {
            entity.setMaterial(foundMaterial.get());
        } else {
            status.addValidationError(TransshipmentActUploadDto.Fields.materialCode,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                            transshipmentActUploadDto.getMaterialCode()));
        }

        entity.setShipmentCondition(resolveShipmentCondition(entity.getOperation()));
        fillRouteNodes(entity, transshipmentActUploadDto);
        fillTanker(entity, transshipmentActUploadDto);

        if (StringUtils.hasText(transshipmentActUploadDto.getCustomsCargoDeclaration())) {
            entity.setCustomsCargoDeclaration(transshipmentActUploadDto.getCustomsCargoDeclaration());
        }

        Collection<TransshipmentActPosition> positions = dtos.stream()
                .map(p -> {
                    Optional<Shipment> shipment = shipmentService.find(ShipmentSearchCriteria.builder()
                            .shippingDocumentNumber(p.getWaybillNumber())
                            .vehicleNumber(p.getVehicleNumber())
                            .build());
                    if (shipment.isPresent()) {
                        TransshipmentActPosition position = new TransshipmentActPosition();
                        position.setShipment(shipment.get());
                        position.setAmount(new Amount(extractAmount(entity.getOperation(), p), uom));

                        if (entity.getOperation() == Operation.DISPATCH) {
                            LocalDate parsed = tryPares(p.getDrainActDate());
                            if (parsed == null) {
                                parsed = tryExcelParse(p.getDrainActDate());
                            }
                            transshipmentActService.find(TransshipmentActSearchCriteria.builder()
                                            .number(p.getDrainActNumber())
                                            .operation(RECEIPT)
                                            .actDate(parsed)
                                            .transshipmentPointId(entity.getTransshipmentPoint() == null
                                                    ? null
                                                    : entity.getTransshipmentPoint().getId())
                                            .cargoType(OIL_PRODUCT)
                                            .build());
                        }
                        return position;
                    }
                    status.addValidationError(TransshipmentActUploadDto.Fields.waybillNumber,
                            format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), p.getWaybillNumber()));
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
        checkExistedAct(entity);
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
        LocalDate parsed = tryPares(date);
        if (parsed == null) {
            parsed = tryExcelParse(date);
        }
        return parsed;
    }

    private LocalDate tryPares(String date) {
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

    private void fillRouteNodes(TransshipmentAct entity, TransshipmentActUploadDto dto) {
        Shipment shipment = shipmentService.find(ShipmentSearchCriteria.builder()
                    .shippingDocumentNumber(dto.getWaybillNumber())
                    .vehicleNumber(dto.getVehicleNumber())
                    .build())
                .orElseThrow();

        if (entity.getOperation() == Operation.RECEIPT) {
            entity.setTransshipmentPoint(shipment.getDestinationStation());
            entity.setDestinationPoint(entity.getTransshipmentPoint());
        } else {
            entity.setTransshipmentPoint(shipment.getDestinationStation());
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

    private void checkExistedAct(TransshipmentAct transshipmentAct) {
        transshipmentActService.find(TransshipmentActSearchCriteria.builder()
                .number(transshipmentAct.getNumber())
                .operation(mapOperation(transshipmentAct.getOperation()))
                .actDate(transshipmentAct.getDate())
                .transshipmentPointId(transshipmentAct.getTransshipmentPoint() != null
                        ? transshipmentAct.getTransshipmentPoint().getId()
                        : null)
                .cargoType(OIL_PRODUCT)
                .build())
                .ifPresent(existed -> transshipmentAct.setId(existed.getId()));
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
