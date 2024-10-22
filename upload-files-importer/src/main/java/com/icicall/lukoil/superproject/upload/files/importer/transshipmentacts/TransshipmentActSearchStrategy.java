package com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts;

import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActs;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReceiptDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.upload.files.importer.impl.EntitySearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.data.util.Optionals;
import org.springframework.stereotype.Component;

import java.time.Year;
import java.time.temporal.TemporalAdjusters;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.PIPE;
import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL_PRODUCT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_EXTERNAL_CODE_MAPPING;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts.TransportDocumentFieldsHandler.defineTransshipmentPoint;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActSearchStrategy
        implements EntitySearchStrategy<RouteTelegramReceiptDto, TransshipmentAct> {
    ResourceBundle filesImporterMessagesBundle;
    TransportHubService transportHubService;
    TransshipmentActs transshipmentActs;
    ShipmentConditionService shipmentConditionService;
    RouteNodeService routeNodeService;
    ShippingDocumentService shippingDocumentService;

    @Override
    public Optional<TransshipmentAct> findCorrespondingEntity(RouteTelegramReceiptDto dto,
                                                              UploadResult.Builder<TransshipmentAct> status) {
        val actDate = ConversionUtils.convertUploadedToDate(dto.getReceiptActDate());

        Optional<ShippingDocument> foundShippingDocument = shippingDocumentService.find(
                ShippingDocumentSearchCriteria.builder()
                        .routeTelegramNumber(dto.getRouteTelegram().strip())
                        .routeTelegramPeriod(Year.from(actDate))
                        .build());

        if (foundShippingDocument.isEmpty()) {
            status.addError(UploadResult.Category.MISSING_ENTITY,
                    RouteTelegramReceiptDto.Fields.routeTelegram,
                    dto.getRouteTelegram(),
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getRouteTelegram()));
            return Optional.empty();
        }

        PlanBatch planBatch = foundShippingDocument.get()
                .getPlanBatch();

        Optional<RouteNode> transshipmentPoint = Optionals.firstNonEmpty(
                () -> defineTransshipmentPoint(planBatch, transportHubService),
                () -> Optional.ofNullable(dto.getDestinationPoint())
                        .map(String::trim)
                        .flatMap(s -> routeNodeService.findByCode(s, ExternalEncodingDictionaryBelonging.TN)));

        if (transshipmentPoint.isEmpty()) {
            status.addError(UploadResult.Category.MISSING_MAPPING,
                    RouteTelegramReceiptDto.Fields.destinationPoint,
                    dto.getDestinationPoint(),
                    format(filesImporterMessagesBundle.getString(MISSING_EXTERNAL_CODE_MAPPING),
                            dto.getDestinationPoint()));
            return Optional.empty();
        }

        UUID pipeShipmentConditionFilter = shipmentConditionService.getByCode(PIPE).getId();

        TransshipmentActSearchCriteria searchCriteria = TransshipmentActSearchCriteria.builder()
                .number(dto.getReceiptActNumber().strip())
                .actionType(ActionType.RECEIPT)
                .cargoType(OIL_PRODUCT)
                .transshipmentPointId(transshipmentPoint.get().getId())
                .shipmentConditionId(pipeShipmentConditionFilter)
                .planBatchId(planBatch.getId())
                .dateSince(actDate.with(TemporalAdjusters.firstDayOfYear()))
                .dateTill(actDate.with(TemporalAdjusters.lastDayOfYear()))
                .onlyActive(true)
                .build();

        Collection<TransshipmentAct> foundActs = transshipmentActs.getActs(searchCriteria);

        if (foundActs.isEmpty()) {
            return Optional.empty();
        }

        foundActs.removeIf(this::isApproved);
        if (foundActs.isEmpty()) {
            status.addInfo(format(filesImporterMessagesBundle.getString("foundTransshipmentActsAlreadyApproved"),
                    dto.getReceiptActNumber()));
            status.skip();
            return Optional.empty();
        }

        foundActs.removeIf(this::havePositionsBeenEdited);
        if (foundActs.isEmpty()) {
            status.addInfo(format(filesImporterMessagesBundle.getString("foundTransshipmentActsAlreadyProcessed"),
                    dto.getReceiptActNumber()));
            status.skip();
            return Optional.empty();
        }

        if (foundActs.size() > 1) {
            status.addError(UploadResult.Category.MISSING_ENTITY,
                    format(filesImporterMessagesBundle.getString("tooManyTransshipmentActsFound"),
                            dto.getReceiptActNumber()));
            return Optional.empty();
        }

        Optional<TransshipmentAct> transshipmentAct = foundActs.stream()
                .findFirst();

        boolean allPositionsWithPlanBatch = transshipmentAct.filter(a -> allPositionsWithPlanBatch(a, planBatch))
                .isPresent();

        if (!allPositionsWithPlanBatch) {
            status.addError(UploadResult.Category.ENTITY_MISMATCH_STATE,
                    format(filesImporterMessagesBundle.getString("tooManyPlanBatchesForTransshipmentAct"),
                            dto.getReceiptActNumber()));
        }

        return transshipmentAct;
    }

    private boolean isApproved(@NonNull TransshipmentAct act) {
        return act.getApproval().getStatus() == Approval.Status.APPROVED;
    }

    private boolean havePositionsBeenEdited(@NonNull TransshipmentAct act) {
        return act.getPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .anyMatch(p -> p.getPreviousTransshipmentAct() != null
                        || p.getShipment() != null
                        || p.getInventoryPositionSurplus() != null);
    }

    private boolean allPositionsWithPlanBatch(@NonNull TransshipmentAct act, PlanBatch planBatch) {
        return act.getPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .allMatch(p -> Objects.equals(p.getPlanBatch(), planBatch));
    }
}
