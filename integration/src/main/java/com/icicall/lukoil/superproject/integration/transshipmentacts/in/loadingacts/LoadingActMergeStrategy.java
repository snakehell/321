package com.icicall.lukoil.superproject.integration.transshipmentacts.in.loadingacts;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.ideal.integrator.importer.api.Status.Message.Scope;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResources;
import com.icicall.lukoil.superproject.application.planbatches.ObjectChangesTracker;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodes;
import com.icicall.lukoil.superproject.application.shipments.Shipments;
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
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.enums.TransshipmentActCreator;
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
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.postingdocuments.PostingDocumentDto;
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
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.text.MessageFormat.format;
import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LoadingActMergeStrategy implements DtoMergeStrategy<LoadingActDtoWrapper, TransshipmentActsWrapper> {
    ResourceBundle messagesBundle;
    TransshipmentActs transshipmentActs;
    Shipments shipments;
    TransshipmentActTypes transshipmentActTypes;
    TransportHubs transportHubs;
    RouteNodes routeNodes;
    MaterialTechnicalResources materialTechnicalResources;
    Uoms uoms;
    Tankers tankers;
    TransshipmentActAdditionalDocumentsChangesTracker additionalDocumentsChangesTracker;

    @Override
    public void merge(LoadingActDtoWrapper dto,
                      TransshipmentActsWrapper entity,
                      Status.Builder<TransshipmentActsWrapper> status) {
        Cache<String, Uom> uomCache = ImportUtils.buildUomCache(uoms);
        Cache<String, RouteNode> routeNodeCache = ImportUtils.buildRouteNodeCache(routeNodes);
        Cache<String, Tanker> tankerCache = ImportUtils.buildTankerCache(tankers);

        dto.getActs()
                .forEach((actData, positions) ->
                        merge(entity, actData, positions, dto, uomCache, routeNodeCache, tankerCache, status));
    }

    private void merge(TransshipmentActsWrapper transshipmentActsWrapper,
                       ActData actData,
                       List<LoadingActDto.Position> positions,
                       LoadingActDtoWrapper dto,
                       Cache<String, Uom> uomCache,
                       Cache<String, RouteNode> routeNodeCache,
                       Cache<String, Tanker> tankerCache,
                       Status.Builder<TransshipmentActsWrapper> status) {
        final Scope scope = Scope.object(format(
                messagesBundle.getString("transshipmentActData"), actData.number(), actData.date(), ""));

        Optional<TransshipmentAct> found = transshipmentActsWrapper.findFirst(actData);
        TransshipmentAct transshipmentAct;

        if (found.isPresent()) {
            transshipmentAct = found.get();

            if (transshipmentAct.getApproval().getStatus() == Approval.Status.APPROVED) {
                status.addValidationError(LoadingActDto.Fields.positions,
                        format(messagesBundle.getString("transshipmentActIsAlreadyApproved"),
                                actData.number(),
                                actData.date()));
                return;
            }

            if (dto.isDeleted()) {
                //признак удаление будет проставлен при сохранении
                return;
            }
        } else {
            if (dto.isDeleted()) {
                status.addInfo(format(messagesBundle.getString("deletedTransshipmentActNotFound"),
                        actData.number(),
                        actData.date()));
                return;
            } else {
                transshipmentAct = create(actData, dto);
                transshipmentActsWrapper.add(actData, transshipmentAct);
            }
        }

        List<RouteNode> transportHubRouteNodes = transportHubs.findRouteNodesFor(
                dto.getTransportHub().getId(),
                actData.getCargoType().name(),
                dto.getShipmentCondition().getTransportationType().name());

        Optional<RouteNode> foundTransshipmentPoint = Optionals.firstNonEmpty(
                () -> Optional.ofNullable(dto.getTransshipmentPoint()),
                () -> transportHubRouteNodes.stream().findFirst());
        if (foundTransshipmentPoint.isEmpty()) {
            status.addValidationError(LoadingActDto.Fields.positions,
                    format(messagesBundle.getString("missingTransshipmentPointForTransshipmentAct"),
                            actData.number(),
                            actData.date()));
        } else {
            transshipmentAct.setTransshipmentPoint(foundTransshipmentPoint.get());
        }

        EntityUtils.setFieldValue(LoadingActDto.Fields.destinationPortCode,
                dto.getLoadingAct().getDestinationPortCode(),
                routeNodeCache::find,
                false,
                transshipmentAct::setDestinationPoint,
                status,
                messagesBundle);

        EntityUtils.setFieldValue(LoadingActDto.Fields.positions,
                actData.mtrCode(),
                materialTechnicalResources::findByCode,
                true,
                transshipmentAct::setMaterial,
                status,
                messagesBundle);

        transshipmentAct.setCargoType(CargoType.valueOf(actData.getCargoType().name()));

        if (ImportUtils.isSea(transshipmentAct.getShipmentCondition())) {
            EntityUtils.setFieldValue(LoadingActDto.Fields.tankerImo,
                    dto.getLoadingAct().getTankerImo(),
                    tankerCache::find,
                    true,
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
                transportHubs.findRouteNodesFor(dto.getTransportHub().getId(), actData.getCargoType().name()),
                uom,
                uomCache,
                actData.getCargoType(),
                status,
                scope);

        if (transshipmentAct.getPositions().isEmpty() || ImportUtils.isDeleted(transshipmentAct)) {
            status.addValidationError(PostingDocumentDto.Fields.acceptances,
                    format(messagesBundle.getString("missingTransshipmentActPositions"),
                            transshipmentAct.getNumber(),
                            transshipmentAct.getDate()));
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

    private TransshipmentAct create(ActData actData, LoadingActDtoWrapper dto) {
        TransshipmentAct act = new TransshipmentAct();

        act.setCreator(TransshipmentActCreator.INTEGRATION);
        act.setNumber(actData.number());
        act.setDate(actData.date());
        act.setDeliveryDate(actData.date());
        act.setApproval(new Approval());
        act.setShipmentCondition(dto.getShipmentCondition());
        act.setActType(resolveTransshipmentActType(dto.getShipmentCondition()));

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
                                LoadingActDtoWrapper dto,
                                List<RouteNode> routeNodes,
                                Uom uom,
                                Cache<String, Uom> uomCache,
                                com.icicall.lukoil.superproject.common.web.cargomovement.CargoType cargoType,
                                Status.Builder<TransshipmentActsWrapper> status,
                                Scope scope) {
        final Set<String> warnings = new HashSet<>();
        Collection<TransshipmentActPosition> actPositions = new HashSet<>();

        Collection<UUID> transshipmentPointIds = routeNodes.stream()
                .map(RouteNode::getId)
                .toList();
        boolean oil = transshipmentAct.getCargoType() == CargoType.OIL;

        for (LoadingActDto.Position position : positions) {
            for (LoadingActDto.PositionExpense expense : position.getExpenses()) {
                for (LoadingActDto.ExpenseAcceptance acceptance : expense.getAcceptances()) {
                    BigDecimal loadingAmount = acceptance.getShippedMass();

                    Integer tankerImo = StringUtils.isBlank(acceptance.getAcceptanceTankerImo())
                            ? null
                            : Integer.parseInt(acceptance.getAcceptanceTankerImo());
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
                                        .filter(p -> p.getShipment() != null && p.getInventoryPositionSurplus() == null)
                                        .filter(p -> isSameVehicle(p, vehicleNumber, tankerImo))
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
                    } else if (!actData.isEmpty()) {
                        TransshipmentAct previousAct = actData.get(0).getFirst();

                        for (TransshipmentActPosition transshipmentActPosition : actData.get(0).getSecond()) {
                            if (loadingAmount.signum() < 1) {
                                break;
                            }
                            BigDecimal positionAmount = transshipmentActPosition.getAmount().getValue();

                            if (loadingAmount.compareTo(positionAmount) < 0) {
                                positionAmount = loadingAmount;
                            }

                            TransshipmentActPosition filled = ImportUtils.fillTransshipmentActPosition(
                                    transshipmentAct,
                                    transshipmentActPosition.getShipment(),
                                    null,
                                    previousAct,
                                    oil && positions.isEmpty(),
                                    position.getCustomDeclarationNumber(),
                                    dto.getLoadingAct().getExpenseInvoiceId().toString(),
                                    oil ? null : positionAmount,
                                    uom,
                                    oil ? null : positionAmount,
                                    oil ? positionAmount : null,
                                    oil ? expense.getVolumeOperation() : null,
                                    uomCache);

                            actPositions.add(filled);
                            loadingAmount = loadingAmount.subtract(positionAmount);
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
    }

    private boolean isSameVehicle(TransshipmentActPosition position, String vehicleNumber, Integer tankerImo) {
        Shipment shipment = position.getShipment();
        return (!StringUtils.isBlank(vehicleNumber) && Objects.equals(shipment.getVehicleNumber(), vehicleNumber))
                || (tankerImo != null && Objects.equals(extractField(shipment.getTanker(), Tanker::getImo), tankerImo));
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
}
