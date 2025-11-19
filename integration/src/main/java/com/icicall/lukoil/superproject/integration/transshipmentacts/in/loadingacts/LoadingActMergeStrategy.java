package com.icicall.lukoil.superproject.integration.transshipmentacts.in.loadingacts;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.ideal.integrator.importer.api.Status.Message.Scope;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResources;
import com.icicall.lukoil.superproject.application.planbatches.ObjectChangesTracker;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodes;
import com.icicall.lukoil.superproject.application.tankers.Tankers;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubs;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActAdditionalDocumentsChangesTracker;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActs;
import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypes;
import com.icicall.lukoil.superproject.application.uoms.Uoms;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.utils.Cache;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActNextStageAmount;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.enums.TransshipmentActCreator;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActType;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.ActData;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.ImportUtils;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.QualityPassport;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.TransshipmentActsWrapper;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.data.util.Optionals;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.BigDecimalUtils.isEqual;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.text.MessageFormat.format;
import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LoadingActMergeStrategy implements DtoMergeStrategy<ActDataWrapper, TransshipmentActsWrapper> {
    ResourceBundle messagesBundle;
    TransshipmentActs transshipmentActs;
    TransshipmentActTypes transshipmentActTypes;
    TransportHubs transportHubs;
    RouteNodes routeNodes;
    MaterialTechnicalResources materialTechnicalResources;
    Uoms uoms;
    Tankers tankers;
    TransshipmentActAdditionalDocumentsChangesTracker additionalDocumentsChangesTracker;

    @Override
    public void merge(ActDataWrapper dto,
                      TransshipmentActsWrapper entity,
                      Status.Builder<TransshipmentActsWrapper> status) {
        final Cache<String, Uom> uomCache = ImportUtils.buildUomCache(uoms);
        final Cache<String, RouteNode> routeNodeCache = ImportUtils.buildRouteNodeCache(routeNodes);
        final Cache<String, Tanker> tankerCache = ImportUtils.buildTankerCache(tankers);
        final ActData actData = dto.actData();
        final List<LoadingActDto.Position> positions = dto.positions();
        final Scope scope = Scope.object(
                format(messagesBundle.getString("transshipmentActData"), actData.number(), actData.date(), ""));

        Optional<TransshipmentAct> found = entity.findFirst(actData);
        TransshipmentAct transshipmentAct;

        if (found.isPresent()) {
            transshipmentAct = found.get();

            if (transshipmentAct.getApproval().getStatus() == Approval.Status.APPROVED) {
                status.addValidationError(scope, messagesBundle.getString("transshipmentActIsAlreadyApproved"));
                return;
            }

            if (dto.deleted()) {
                //признак удаление будет проставлен при сохранении
                return;
            }
        } else {
            if (dto.deleted()) {
                status.addWarning(scope, messagesBundle.getString("deletedTransshipmentActNotFound"));
                return;
            } else {
                transshipmentAct = create(actData, dto);
                entity.add(actData, transshipmentAct);
            }
        }

        List<RouteNode> transportHubRouteNodes = transportHubs.findRouteNodesFor(
                dto.transportHub().getId(),
                actData.getCargoType().name(),
                dto.shipmentCondition().getTransportationType().name());

        Optional<RouteNode> foundTransshipmentPoint = Optionals.firstNonEmpty(
                () -> Optional.ofNullable(dto.transshipmentPoint()),
                () -> transportHubRouteNodes.stream().findFirst());
        if (foundTransshipmentPoint.isEmpty()) {
            status.addValidationError(scope, messagesBundle.getString("missingTransshipmentPointForTransshipmentAct"));
        } else {
            transshipmentAct.setTransshipmentPoint(foundTransshipmentPoint.get());
        }

        EntityUtils.setFieldValue(scope.getChild(LoadingActDto.Fields.destinationPortCode),
                dto.destinationPortCode(),
                routeNodeCache::find,
                false,
                transshipmentAct::setDestinationPoint,
                status,
                messagesBundle);

        EntityUtils.setFieldValue(scope.getChild(LoadingActDto.Position.Fields.productCode),
                actData.mtrCode(),
                materialTechnicalResources::findByCode,
                true,
                transshipmentAct::setMaterial,
                status,
                messagesBundle);

        transshipmentAct.setCargoType(CargoType.valueOf(actData.getCargoType().name()));

        if (ImportUtils.isWater(transshipmentAct.getShipmentCondition())) {
            EntityUtils.setFieldValue(scope.getChild(LoadingActDto.Fields.tankerImo),
                    actData.tankerImo(),
                    tankerCache::find,
                    false,
                    transshipmentAct::setTanker,
                    status,
                    messagesBundle);
        } else {
            transshipmentAct.setTanker(null);
        }

        transshipmentAct.setDocumentValue(actData.documentValue());

        Uom uom = ImportUtils.getUomBy(
                transshipmentAct.getShipmentCondition(), transshipmentAct.getCargoType(), uomCache);

        mergePositions(transshipmentAct,
                positions,
                dto,
                transportHubs.findRouteNodesFor(dto.transportHub().getId(), actData.getCargoType().name()),
                uom,
                uomCache,
                actData.getCargoType(),
                status,
                scope);

        if (transshipmentAct.getPositions().isEmpty() || ImportUtils.isDeleted(transshipmentAct)) {
            status.addValidationError(scope, messagesBundle.getString("missingTransshipmentActPositions"));
            return;
        }

        positions.stream()
                .map(LoadingActDto.Position::getQualityIndicators)
                .findFirst()
                .ifPresent(qualityIndicators -> ImportUtils.mergeVolumeWeightRecalculationParams(
                        transshipmentAct, qualityIndicators, uomCache));

        BigDecimal transshipmentActAmount = ImportUtils.activePositionsStream(transshipmentAct)
                .map(TransshipmentActPosition::getAmount)
                .map(Amount::getValue)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (transshipmentActAmount.signum() == 0) {
            status.addValidationError(scope, messagesBundle.getString("missingTransshipmentActAmount"));
            return;
        }

        if (!isEqual(actData.documentValue(), transshipmentActAmount)) {
            status.addValidationError(scope, messagesBundle.getString("incorrectTransshipmentActAmount"));
            return;
        }

        transshipmentAct.setAmount(new Amount(transshipmentActAmount, uom));

        transshipmentAct.getAdditionalAmounts().clear();

        if (transshipmentAct.getCargoType() == CargoType.OIL) {
            Uom tonGrossUom = uomCache.find(KsssCodeConstants.Uom.TON_GROSS).get();
            BigDecimal volumeTonGross = ImportUtils.sumPositionAdditionalAmounts(transshipmentAct, tonGrossUom, null);
            if (volumeTonGross != null) {
                transshipmentAct.getAdditionalAmounts()
                        .add(new Amount(volumeTonGross, tonGrossUom));
            }

            Uom tonUom = uomCache.find(KsssCodeConstants.Uom.TON).get();
            BigDecimal volumeTonGost = ImportUtils.sumPositionAdditionalAmounts(transshipmentAct, tonUom, null);
            if (volumeTonGost != null) {
                transshipmentAct.getAdditionalAmounts()
                        .add(new Amount(volumeTonGost, tonUom));
            }

            //TODO: add barrels
        }

        mergeAdditionalDocuments(transshipmentAct, positions);
    }

    private TransshipmentAct create(ActData actData, ActDataWrapper dto) {
        TransshipmentAct act = new TransshipmentAct();

        act.setCreator(TransshipmentActCreator.INTEGRATION);
        act.setNumber(actData.number());
        act.setDate(actData.date());
        act.setDeliveryDate(actData.date());
        act.setApproval(new Approval());
        act.setShipmentCondition(dto.shipmentCondition());
        act.setActType(resolveTransshipmentActType(dto.shipmentCondition()));

        return act;
    }

    private TransshipmentActType resolveTransshipmentActType(ShipmentCondition shipmentCondition) {
        val searchCriteria = TransshipmentActTypeSearchCriteria.builder()
                .actionType(ActionType.DISPATCH)
                .shipmentConditionId(shipmentCondition.getId())
                .outside(false)
                .build();

        return transshipmentActTypes.find(searchCriteria)
                .orElseThrow(() -> new NoSuchElementException(
                        String.format("No act type found with action type %s and shipment condition %s",
                                ActionType.DISPATCH,
                                shipmentCondition.getCode())));
    }

    private void mergePositions(TransshipmentAct transshipmentAct,
                                List<LoadingActDto.Position> positions,
                                ActDataWrapper dto,
                                List<RouteNode> routeNodes,
                                Uom uom,
                                Cache<String, Uom> uomCache,
                                com.icicall.lukoil.superproject.common.web.cargomovement.CargoType cargoType,
                                Status.Builder<TransshipmentActsWrapper> status,
                                Scope scope) {
        final Set<String> warnings = new HashSet<>();
        Collection<TransshipmentActPosition> actPositions = new HashSet<>();
        Collection<TransshipmentActPosition> existedPositions = new HashSet<>(transshipmentAct.getPositions());

        Collection<UUID> transshipmentPointIds = routeNodes.stream()
                .map(RouteNode::getId)
                .toList();
        boolean oil = transshipmentAct.getCargoType() == CargoType.OIL;

        for (LoadingActDto.Position position : positions) {
            for (LoadingActDto.PositionExpense expense : position.getExpenses()) {
                for (LoadingActDto.ExpenseAcceptance acceptance : expense.getAcceptances()) {
                    BigDecimal loadingAmount = acceptance.getShippedMass();

                    String tankerImo = StringUtils.strip(acceptance.getAcceptanceTankerImo());
                    String vehicleNumber = tankerImo != null
                            ? null
                            : acceptance.getAcceptanceTransportNumber();

                    Collection<TransshipmentAct> previousActs = transshipmentActs.getActs(
                                    TransshipmentActSearchCriteria.builder()
                                            .actionType(ActionType.RECEIPT)
                                            .actDate(acceptance.getAcceptanceDocumentDate())
                                            .transshipmentPointIds(transshipmentPointIds)
                                            .cargoType(cargoType)
                                            .actAmount(expense.getMass())
                                            .onlyActive(true)
                                            .build());

                    List<Pair<TransshipmentAct, List<TransshipmentActPosition>>> actData = previousActs.stream()
                            .map(act -> {
                                List<TransshipmentActPosition> foundPositions = ImportUtils.activePositionsStream(act)
                                        .filter(p -> oil
                                                    || (p.getShipment() != null
                                                            && p.getInventoryPositionSurplus() == null
                                                            && isSameVehicle(p, vehicleNumber, tankerImo)))
                                        .sorted(comparing(p -> p.getAmount().getValue(), nullsLast(naturalOrder())))
                                        .collect(Collectors.toCollection(ArrayList::new));
                                if (foundPositions.isEmpty()) {
                                    return null;
                                }
                                return Pair.of(act, foundPositions);
                            })
                            .filter(Objects::nonNull)
                            .toList();

                    if (actData.size() > 1) {
                        val message = format(messagesBundle.getString("tooManyReceiptsFoundWithParams"),
                                acceptance.getAcceptanceDocumentDate(),
                                StringUtils.join("/",
                                        acceptance.getAcceptanceTransportNumber(),
                                        acceptance.getAcceptanceTankerImo()),
                                expense.getMass());
                        status.addWarning(scope, message);
                    }
                    for (Pair<TransshipmentAct, List<TransshipmentActPosition>> pair : actData) {
                        TransshipmentAct previousAct = pair.getFirst();

                        Map<PositionAggregate, BigDecimal> availableAmounts = new HashMap<>(pair.getSecond().size());
                        Set<PositionAggregate> processed = new HashSet<>();

                        for (TransshipmentActPosition transshipmentActPosition : pair.getSecond()) {
                            if (loadingAmount.signum() < 1) {
                                break;
                            }
                            PositionAggregate positionAggregate = new PositionAggregate(
                                    transshipmentAct.getCargoType(),
                                    extractField(transshipmentActPosition.getShipment(), Shipment::getId),
                                    transshipmentActPosition.getContainerNumber(),
                                    extractField(transshipmentActPosition.getPlanBatch(), PlanBatch::getId));

                            if (!processed.add(positionAggregate)) {
                                continue;
                            }

                            BigDecimal positionAmount = buildTotalAmount(previousAct, positionAggregate);

                            PositionAggregate availableAmountKey = new PositionAggregate(
                                    transshipmentAct.getCargoType(),
                                    extractField(transshipmentActPosition.getShipment(), Shipment::getId),
                                    null,
                                    extractField(transshipmentActPosition.getPlanBatch(), PlanBatch::getId));

                            BigDecimal availableAmount = availableAmounts.computeIfAbsent(availableAmountKey,
                                            k -> buildDistributableAmount(previousAct, k, transshipmentAct.getId()));

                            positionAmount = positionAmount.min(availableAmount);

                            if (loadingAmount.compareTo(positionAmount) < 0) {
                                positionAmount = loadingAmount;
                            }

                            TransshipmentActPosition filled = ImportUtils.fillTransshipmentActPosition(existedPositions,
                                    transshipmentAct.getCargoType(),
                                    transshipmentActPosition.getShipment(),
                                    transshipmentActPosition.getContainerNumber(),
                                    null,
                                    previousAct,
                                    oil && positions.isEmpty(),
                                    position.getCustomDeclarationNumber(),
                                    dto.expenseInvoiceId().toString(),
                                    oil ? null : positionAmount,
                                    uom,
                                    null,
                                    oil ? positionAmount : null,
                                    oil ? expense.getVolumeOperation() : null,
                                    uomCache);

                            filled.setTransshipmentAct(transshipmentAct);
                            existedPositions.remove(filled);
                            actPositions.add(filled);
                            loadingAmount = loadingAmount.subtract(positionAmount);
                            BigDecimal finalPositionAmount = positionAmount;
                            availableAmounts.computeIfPresent(availableAmountKey,
                                    (k, v) -> v.subtract(finalPositionAmount));
                        }
                    }

                    if (loadingAmount.signum() > 0) {
                        warnings.add(format(
                                messagesBundle.getString("loadingActAcceptanceMassNotFullyDistributed"),
                                StringUtils.join("/",
                                        acceptance.getAcceptanceTransportNumber(),
                                        acceptance.getAcceptanceTankerImo())));
                    }
                }
            }
        }

        warnings.forEach(s -> status.addWarning(scope, s));

        transshipmentAct.getPositions()
                .forEach(position -> {
                    if (!actPositions.contains(position)) {
                        position.setDeleted(true);
                    }
                });

        actPositions.forEach(position -> transshipmentAct.getPositions().add(position));
    }

    private boolean isSameVehicle(TransshipmentActPosition position, String vehicleNumber, String tankerImo) {
        String positionVehicleNumber;
        Tanker positionTanker;

        if (position.getPreviousTransshipmentAct() != null) {
            TransshipmentAct previousAct = position.getPreviousTransshipmentAct();
            positionVehicleNumber = previousAct.getVehicleNumber();
            positionTanker = previousAct.getTanker();
        } else {
            Shipment shipment = position.getShipment();
            positionVehicleNumber = shipment.getVehicleNumber();
            positionTanker = shipment.getTanker();
        }

        return (!StringUtils.isBlank(vehicleNumber) && Objects.equals(positionVehicleNumber, vehicleNumber))
                || (!StringUtils.isBlank(tankerImo)
                        && Objects.equals(extractField(positionTanker, t -> String.valueOf(t.getImo())), tankerImo));
    }

    private BigDecimal buildDistributableAmount(TransshipmentAct act,
                                                PositionAggregate positionAggregate,
                                                UUID distributedTransshipmentActId) {
        BigDecimal actAmount = buildTotalAmount(act, positionAggregate);

        if (positionAggregate.cargoType() == CargoType.OIL_PRODUCT) {
            TransshipmentActNextStageAmount nextStageAmount = transshipmentActs.getNextStageAmounts(act.getId(),
                    distributedTransshipmentActId,
                    positionAggregate.shipmentId());

            return actAmount.subtract(nextStageAmount.getTotal());
        } else {
            return actAmount;
        }
    }

    private BigDecimal buildTotalAmount(TransshipmentAct act, PositionAggregate positionAggregate) {
        Predicate<TransshipmentActPosition> positionFilter = positionAggregate.cargoType() == CargoType.OIL
                ? p -> p.getPlanBatch() != null
                        && Objects.equals(p.getPlanBatch().getId(), positionAggregate.planBatchId())
                : p -> p.getShipment() != null
                        && p.getInventoryPositionSurplus() == null
                        && Objects.equals(p.getShipment().getId(), positionAggregate.shipmentId())
                        && Objects.equals(p.getContainerNumber(), positionAggregate.containerNumber());
        return act.getPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .filter(positionFilter)
                .map(TransshipmentActPosition::getAmount)
                .map(Amount::getValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void mergeAdditionalDocuments(TransshipmentAct transshipmentAct, List<LoadingActDto.Position> positions) {
        ObjectChangesTracker.ComparedObjectBuilder previousDocs =
                additionalDocumentsChangesTracker.get(transshipmentAct);

        Set<QualityPassport> qualityPassports = new HashSet<>();
        Set<LocalDate> cargoManifestStampDates = new HashSet<>();
        Set<Pair<String, LocalDate>> loadingInstructions = new HashSet<>();

        for (LoadingActDto.Position position : positions) {
            if (!StringUtils.isBlank(position.getQualityPassportNumber())
                    && position.getQualityPassportDate() != null) {
                qualityPassports.add(
                        new QualityPassport(position.getQualityPassportNumber(), position.getQualityPassportDate()));
            }

            if (position.getLoadingAllowedStampDate() != null) {
                cargoManifestStampDates.add(position.getLoadingAllowedStampDate());
            }

            if (!StringUtils.isBlank(position.getLoadingInstructionNumber())
                    && position.getLoadingInstructionDate() != null) {
                loadingInstructions.add(
                        Pair.of(position.getLoadingInstructionNumber(), position.getLoadingInstructionDate()));
            }
        }

        ImportUtils.mergeQualityPassports(transshipmentAct, qualityPassports);
        ImportUtils.mergeCargoManifestStampDate(transshipmentAct, cargoManifestStampDates);
        ImportUtils.mergeLoadingInstructions(transshipmentAct, loadingInstructions);

        boolean needToUpAdditionalDocumentsVersion = additionalDocumentsChangesTracker.isModified(
                previousDocs, additionalDocumentsChangesTracker.get(transshipmentAct));
        if (needToUpAdditionalDocumentsVersion) {
            transshipmentAct.setAdditionalDocumentsVersion(Instant.now());
        }
    }

    private record PositionAggregate(CargoType cargoType,
                                     UUID shipmentId,
                                     String containerNumber,
                                     Integer planBatchId) {}
}
