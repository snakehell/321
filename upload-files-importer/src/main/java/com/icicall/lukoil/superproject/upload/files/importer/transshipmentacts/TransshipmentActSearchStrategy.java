package com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts;

import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActs;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.mailings.routetelegramsummary.MessageType;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReceiptDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.enums.TransshipmentActCreator;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import com.icicall.lukoil.superproject.upload.files.importer.impl.EntitySearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.data.util.Optionals;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Year;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.PIPE;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.mailings.routetelegramsummary.MessageType.ALREADY_EDITED_CONVERTER_ACTS;
import static com.icicall.lukoil.superproject.common.mailings.routetelegramsummary.MessageType.ALREADY_PROCESSED_ACTS;
import static com.icicall.lukoil.superproject.common.mailings.routetelegramsummary.MessageType.MISSING_ROUTE_TELEGRAMS;
import static com.icicall.lukoil.superproject.common.mailings.routetelegramsummary.MessageType.MISSING_TRANSSHIPMENT_POINTS;
import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL_PRODUCT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_EXTERNAL_CODE_MAPPING;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts.TransportDocumentFieldsHandler.defineTransshipmentPoint;
import static java.text.MessageFormat.format;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActSearchStrategy
        implements EntitySearchStrategy<RouteTelegramReceiptDto, TransshipmentAct> {
    ResourceBundle bundle;
    TransportHubService transportHubService;
    TransshipmentActs transshipmentActs;
    RouteNodeService routeNodeService;
    ShippingDocumentService shippingDocumentService;
    Map<MessageType, List<String>> messages;
    Uom tonUom;
    ShipmentCondition pipeShipmentCondition;

    public TransshipmentActSearchStrategy(ResourceBundle bundle,
                                          TransportHubService transportHubService,
                                          TransshipmentActs transshipmentActs,
                                          ShipmentConditionService shipmentConditionService,
                                          RouteNodeService routeNodeService,
                                          ShippingDocumentService shippingDocumentService,
                                          UomService uomService,
                                          Map<MessageType, List<String>> messages) {
        this.bundle = bundle;
        this.transportHubService = transportHubService;
        this.transshipmentActs = transshipmentActs;
        this.routeNodeService = routeNodeService;
        this.shippingDocumentService = shippingDocumentService;
        this.messages = messages;

        pipeShipmentCondition = shipmentConditionService.findByCode(PIPE)
                .orElseThrow(() -> new NoSuchElementException("No shipment condition found with code " + PIPE));
        tonUom = uomService.findByCode(TON)
                .orElseThrow(() -> new NoSuchElementException("No uom found with code " + TON));
    }

    @Override
    public Optional<TransshipmentAct> findCorrespondingEntity(RouteTelegramReceiptDto dto,
                                                              UploadResult.Builder<TransshipmentAct> status) {
        val actDate = ConversionUtils.convertUploadedToDate(dto.getReceiptActDate());

        Optional<ShippingDocument> foundShippingDocument = shippingDocumentService.find(
                ShippingDocumentSearchCriteria.builder()
                        .routeTelegramNumber(dto.getRouteTelegram().strip())
                        .routeTelegramPeriod(Year.from(actDate))
                        .onlyActive(true)
                        .build());

        if (foundShippingDocument.isEmpty()) {
            val message = format(bundle.getString(UNKNOWN_OBJECT_CODE), dto.getRouteTelegram());
            addMessage(MISSING_ROUTE_TELEGRAMS, message);

            status.addError(UploadResult.Category.MISSING_ENTITY,
                    RouteTelegramReceiptDto.Fields.routeTelegram,
                    dto.getRouteTelegram(),
                    message);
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
            val message = format(bundle.getString(MISSING_EXTERNAL_CODE_MAPPING), dto.getDestinationPoint());

            addMessage(MISSING_TRANSSHIPMENT_POINTS, message);

            status.addError(UploadResult.Category.MISSING_MAPPING,
                    RouteTelegramReceiptDto.Fields.destinationPoint,
                    dto.getDestinationPoint(),
                    message);

            return Optional.empty();
        }

        TransshipmentActSearchCriteria searchCriteria = TransshipmentActSearchCriteria.builder()
                .number(dto.getReceiptActNumber().strip())
                .actionType(ActionType.RECEIPT)
                .cargoType(OIL_PRODUCT)
                .transshipmentPointId(transshipmentPoint.get().getId())
                .shipmentConditionId(pipeShipmentCondition.getId())
                .planBatchId(planBatch.getId())
                .dateSince(actDate.with(TemporalAdjusters.firstDayOfYear()))
                .dateTill(actDate.with(TemporalAdjusters.lastDayOfYear()))
                .onlyActive(true)
                .build();

        Collection<TransshipmentAct> foundActs = transshipmentActs.getActs(searchCriteria);

        if (foundActs.isEmpty()) {
            return Optional.empty();
        }

        BigDecimal amount = ConversionUtils.convertToExistBigDecimal(dto.getValue())
                .divide(ConversionUtils.THOUSAND, 3, RoundingMode.HALF_UP);
        Amount actAmount = new Amount(amount, tonUom);

        if (foundActs.size() > 1) {
            foundActs.stream()
                    .filter(this::havePositionsBeenEdited)
                    .filter(a -> needToCorrect(a, actAmount, actDate))
                    .map(a -> new ActData(a, dto.getRouteTelegram()))
                    .distinct()
                    .sorted(Comparator.comparing(ActData::getDate))
                    .forEach(a -> addMessage(ALREADY_PROCESSED_ACTS, buildMessage(a)));
        } else if (foundActs.size() == 1) {
            foundActs.stream()
                    .findFirst()
                    .filter(this::havePositionsBeenEdited)
                    .filter(a -> needToCorrect(a, actAmount, actDate))
                    .map(a -> new ActData(a, dto.getRouteTelegram()))
                    .ifPresent(a -> {
                        MessageType messageType = a.isActCreatedByRouteTelegramSummary()
                                ? ALREADY_EDITED_CONVERTER_ACTS
                                : ALREADY_PROCESSED_ACTS;
                        addMessage(messageType, buildMessage(a));
                    });
        }

        foundActs.removeIf(this::isApproved);
        if (foundActs.isEmpty()) {
            status.addInfo(format(bundle.getString("foundTransshipmentActsAlreadyApproved"),
                    dto.getReceiptActNumber()));
            status.skip();
            return Optional.empty();
        }

        foundActs.removeIf(this::havePositionsBeenEdited);
        if (foundActs.isEmpty()) {
            status.addInfo(format(bundle.getString("foundTransshipmentActsAlreadyProcessed"),
                    dto.getReceiptActNumber()));
            status.skip();
            return Optional.empty();
        }

        if (foundActs.size() > 1) {
            status.addError(UploadResult.Category.MISSING_ENTITY,
                    format(bundle.getString("tooManyTransshipmentActsFound"),
                            dto.getReceiptActNumber()));
            return Optional.empty();
        }

        Optional<TransshipmentAct> transshipmentAct = foundActs.stream()
                .findFirst();

        boolean allPositionsWithPlanBatch = transshipmentAct.filter(a -> allPositionsWithPlanBatch(a, planBatch))
                .isPresent();

        if (!allPositionsWithPlanBatch) {
            status.addError(UploadResult.Category.ENTITY_MISMATCH_STATE,
                    format(bundle.getString("tooManyPlanBatchesForTransshipmentAct"),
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

    private boolean needToCorrect(TransshipmentAct act, Amount newAmount, LocalDate newDate) {
        Amount oldAmount = act.getAmount();

        return !Objects.equals(act.getDate(), newDate)
                || newAmount.getValue().compareTo(oldAmount.getValue()) != 0
                || !Objects.equals(newAmount.getUom(), oldAmount.getUom());
    }

    private String buildMessage(ActData actData) {
        return format(bundle.getString("formattedActDataByRouteTelegramSummary"),
                actData.getNumber(),
                DateUtils.getDateFormatter().format(actData.getDate()),
                actData.getRouteTelegram(),
                actData.isActCreatedByRouteTelegramSummary()
                        ? ""
                        : bundle.getString("actCreatedNotByRouteTelegramSummary"));
    }

    private boolean allPositionsWithPlanBatch(@NonNull TransshipmentAct act, PlanBatch planBatch) {
        return act.getPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .allMatch(p -> Objects.equals(p.getPlanBatch(), planBatch));
    }

    private void addMessage(MessageType messageType, String message) {
        List<String> existedMessages = messages.computeIfAbsent(messageType, k -> new ArrayList<>());
        if (!existedMessages.contains(message)) {
            existedMessages.add(message);
        }
    }

    @Value
    private static class ActData {
        String number;
        LocalDate date;
        TransshipmentActCreator creator;
        Amount amount;
        String routeTelegram;

        ActData(TransshipmentAct transshipmentAct, String routeTelegram) {
            number = transshipmentAct.getNumber();
            date = transshipmentAct.getDate();
            creator = transshipmentAct.getCreator();
            amount = transshipmentAct.getAmount();

            this.routeTelegram = routeTelegram;
        }

        boolean isActCreatedByRouteTelegramSummary() {
            return creator == TransshipmentActCreator.CONVERTER;
        }
    }
}
