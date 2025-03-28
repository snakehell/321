package com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts;

import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceService;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActs;
import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypes;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult.Builder;
import com.icicall.lukoil.superproject.common.uploads.UploadResult.Category;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReceiptDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.enums.TransshipmentActCreator;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActType;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import com.icicall.lukoil.superproject.upload.files.importer.impl.DtoMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.data.util.Optionals;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Year;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Predicate;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.PIPE;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_EXTERNAL_CODE_MAPPING;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts.TransportDocumentFieldsHandler.defineTransshipmentPoint;
import static java.text.MessageFormat.format;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActMergeStrategy implements DtoMergeStrategy<RouteTelegramReceiptDto, TransshipmentAct> {
    ResourceBundle filesImporterMessagesBundle;
    ShippingDocumentService shippingDocumentService;
    MaterialTechnicalResourceService mtrService;
    RouteNodeService routeNodeService;
    TransshipmentActTypes transshipmentActTypes;
    TransportHubService transportHubService;
    TransshipmentActs transshipmentActs;
    ShipmentCondition pipeShipmentCondition;
    Uom tonUom;

    public TransshipmentActMergeStrategy(ResourceBundle filesImporterMessagesBundle,
                                         ShippingDocumentService shippingDocumentService,
                                         MaterialTechnicalResourceService mtrService,
                                         RouteNodeService routeNodeService,
                                         TransshipmentActTypes transshipmentActTypes,
                                         TransportHubService transportHubService,
                                         TransshipmentActs transshipmentActs,
                                         ShipmentConditionService shipmentConditionService,
                                         UomService uomService) {
        this.filesImporterMessagesBundle = filesImporterMessagesBundle;
        this.shippingDocumentService = shippingDocumentService;
        this.mtrService = mtrService;
        this.routeNodeService = routeNodeService;
        this.transshipmentActTypes = transshipmentActTypes;
        this.transportHubService = transportHubService;
        this.transshipmentActs = transshipmentActs;

        pipeShipmentCondition = shipmentConditionService.findByCode(PIPE)
                .orElseThrow(() -> new NoSuchElementException("No shipment condition found with code " + PIPE));
        tonUom = uomService.findByCode(TON)
                .orElseThrow(() -> new NoSuchElementException("No uom found with code " + TON));
    }

    @Override
    public void merge(RouteTelegramReceiptDto dto, TransshipmentAct entity, Builder<TransshipmentAct> status) {
        boolean newEntity = !StringUtils.hasText(entity.getNumber());
        val actDate = ConversionUtils.convertUploadedToDate(dto.getReceiptActDate());

        Optional<ShippingDocument> foundShippingDocument = shippingDocumentService.find(
                ShippingDocumentSearchCriteria.builder()
                        .routeTelegramNumber(dto.getRouteTelegram().strip())
                        .routeTelegramPeriod(Year.from(actDate))
                        .onlyActive(true)
                        .build());

        if (foundShippingDocument.isEmpty()) {
            status.addError(Category.MISSING_ENTITY,
                    RouteTelegramReceiptDto.Fields.routeTelegram,
                    dto.getRouteTelegram(),
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getRouteTelegram()));
            return;
        }

        ShippingDocument shippingDocument = foundShippingDocument.get();
        PlanBatch planBatch = shippingDocument.getPlanBatch();

        if (newEntity) {
            fillNewEntity(dto, planBatch, entity, status);
        }

        if (status.hasErrors()) {
            return;
        }

        entity.setDate(actDate);
        entity.setDeliveryDate(actDate);

        //TODO: add uom constant to config
        BigDecimal amount = ConversionUtils.convertToExistBigDecimal(dto.getValue())
                .divide(ConversionUtils.THOUSAND, 3, RoundingMode.HALF_UP);

        entity.setAmount(new Amount(amount, tonUom));
        entity.setDocumentValue(amount);

        TransshipmentActPosition position = findPosition(entity);
        position.setPlanBatch(planBatch);
        position.setAmount(new Amount(amount, tonUom));

        cleanupPositions(entity, position);
    }

    private void fillNewEntity(RouteTelegramReceiptDto dto,
                               PlanBatch planBatch,
                               TransshipmentAct entity,
                               Builder<TransshipmentAct> status) {
        entity.setNumber(dto.getReceiptActNumber().trim());

        entity.setCreator(TransshipmentActCreator.CONVERTER);
        entity.setOperation(Operation.RECEIPT);
        entity.setCargoType(CargoType.OIL_PRODUCT);
        entity.setApproval(new Approval());
        entity.setShipmentCondition(pipeShipmentCondition);
        entity.setActType(resolveTransshipmentActType(pipeShipmentCondition));

        Optional<MaterialTechnicalResource> foundMaterial =
                Optionals.firstNonEmpty(() -> Optional.ofNullable(planBatch.getMaterial()),
                        () -> Optional.ofNullable(dto.getMaterialTechnicalResource())
                                .map(String::trim)
                                .flatMap(s -> mtrService.findByCode(s, ExternalEncodingDictionaryBelonging.TN)));
        if (foundMaterial.isPresent()) {
            entity.setMaterial(foundMaterial.get());
        } else {
            status.addError(Category.MISSING_MAPPING,
                    RouteTelegramReceiptDto.Fields.materialTechnicalResource,
                    dto.getMaterialTechnicalResource(),
                    format(filesImporterMessagesBundle.getString(MISSING_EXTERNAL_CODE_MAPPING),
                            dto.getMaterialTechnicalResource()));
        }

        Optional<RouteNode> foundTransshipmentPoint = Optionals.firstNonEmpty(
                () -> defineTransshipmentPoint(planBatch, transportHubService),
                () -> Optional.ofNullable(dto.getDestinationPoint())
                        .map(String::trim)
                        .flatMap(s -> routeNodeService.findByCode(s, ExternalEncodingDictionaryBelonging.TN)));
        if (foundTransshipmentPoint.isPresent()) {
            entity.setTransshipmentPoint(foundTransshipmentPoint.get());
            entity.setDestinationPoint(entity.getTransshipmentPoint());
        } else {
            status.addError(Category.MISSING_MAPPING,
                    RouteTelegramReceiptDto.Fields.destinationPoint,
                    dto.getDestinationPoint(),
                    format(filesImporterMessagesBundle.getString(MISSING_EXTERNAL_CODE_MAPPING),
                            dto.getDestinationPoint()));
        }
    }

    private TransshipmentActType resolveTransshipmentActType(ShipmentCondition shipmentCondition) {
        val shipmentConditionFilter = ShipmentConditionDto.builder()
                .id(shipmentCondition.getId())
                .code(shipmentCondition.getCode())
                .build();

        val searchCriteria = TransshipmentActTypeSearchCriteria.builder()
                .actionType(ActionType.RECEIPT)
                .shipmentCondition(shipmentConditionFilter)
                .outside(false)
                .build();

        return transshipmentActTypes.find(searchCriteria)
                .orElseThrow(() -> new NoSuchElementException(
                        String.format("No act type found with action type %s and shipment condition %s",
                                ActionType.RECEIPT,
                                shipmentCondition.getCode())));
    }

    private TransshipmentActPosition findPosition(TransshipmentAct transshipmentAct) {
        return transshipmentAct.getPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .findFirst()
                .orElseGet(() -> {
                    TransshipmentActPosition position = new TransshipmentActPosition();
                    position.setTransshipmentAct(transshipmentAct);
                    transshipmentAct.getPositions().add(position);

                    return position;
                });
    }

    private void cleanupPositions(TransshipmentAct transshipmentAct, TransshipmentActPosition actualPosition) {
        Predicate<TransshipmentActPosition> searchCondition =
                p -> !p.isDeleted() && !Objects.equals(actualPosition.getId(), p.getId());

        if (transshipmentActs.hasEverBeenApproved(transshipmentAct.getId())) {
            transshipmentAct.getPositions()
                    .stream()
                    .filter(searchCondition)
                    .forEach(p -> p.setDeleted(true));
        } else {
            transshipmentAct.getPositions()
                    .removeIf(searchCondition);
        }
    }
}
