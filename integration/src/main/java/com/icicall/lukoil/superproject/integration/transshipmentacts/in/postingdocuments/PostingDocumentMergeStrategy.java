package com.icicall.lukoil.superproject.integration.transshipmentacts.in.postingdocuments;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.ideal.integrator.importer.api.Status.Message.Scope;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResources;
import com.icicall.lukoil.superproject.application.planbatches.ObjectChangesTracker;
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
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.enums.TransportationType;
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
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.TransshipmentActsWrapper;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.data.util.Optionals;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;

import static java.text.MessageFormat.format;
import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PostingDocumentMergeStrategy
        implements DtoMergeStrategy<PostingDocumentDtoWrapper, TransshipmentActsWrapper> {
    ResourceBundle messagesBundle;
    TransshipmentActs transshipmentActs;
    Shipments shipments;
    TransshipmentActTypes transshipmentActTypes;
    TransportHubs transportHubs;
    MaterialTechnicalResources materialTechnicalResources;
    Uoms uoms;
    Tankers tankers;
    TransshipmentActAdditionalDocumentsChangesTracker additionalDocumentsChangesTracker;

    @Override
    public void merge(PostingDocumentDtoWrapper dto,
                      TransshipmentActsWrapper entity,
                      Status.Builder<TransshipmentActsWrapper> status) {
        Cache<String, Uom> uomCache = ImportUtils.buildUomCache(uoms);
        Cache<String, Tanker> tankerCache = ImportUtils.buildTankerCache(tankers);

        dto.getActs()
                .forEach((actData, acceptances) ->
                        merge(entity, actData, acceptances, dto, uomCache, tankerCache, status));
    }

    private void merge(TransshipmentActsWrapper transshipmentActsWrapper,
                       ActData actData,
                       List<PostingDocumentDto.Acceptance> acceptances,
                       PostingDocumentDtoWrapper dto,
                       Cache<String, Uom> uomCache,
                       Cache<String, Tanker> tankerCache,
                       Status.Builder<TransshipmentActsWrapper> status) {
        final Scope scope = Scope.object(
                format(messagesBundle.getString("transshipmentActData"), actData.number(), actData.date(), ""));

        Optional<TransshipmentAct> found = transshipmentActsWrapper.findFirst(actData);
        TransshipmentAct transshipmentAct;

        if (found.isPresent()) {
            transshipmentAct = found.get();

            if (transshipmentAct.getApproval().getStatus() == Approval.Status.APPROVED) {
                status.addValidationError(scope, messagesBundle.getString("transshipmentActIsAlreadyApproved"));
                return;
            }

            if (dto.isDeleted()) {
                //признак удаление будет проставлен при сохранении
                return;
            }
        } else {
            if (dto.isDeleted()) {
                status.addWarning(scope, messagesBundle.getString("deletedTransshipmentActNotFound"));
                return;
            } else {
                transshipmentAct = create(actData, dto);
                transshipmentActsWrapper.add(actData, transshipmentAct);
            }
        }

        List<RouteNode> routeNodes = transportHubs.findRouteNodesFor(dto.getTransportHub().getId(),
                actData.getCargoType().name(),
                dto.getShipmentCondition().getTransportationType().name());

        Optional<RouteNode> foundTransshipmentPoint = Optionals.firstNonEmpty(
                () -> Optional.ofNullable(dto.getTransshipmentPoint()),
                () -> routeNodes.stream().findFirst());
        if (foundTransshipmentPoint.isEmpty()) {
            status.addValidationError(scope, messagesBundle.getString("missingTransshipmentPointForTransshipmentAct"));
        } else {
            RouteNode routeNode = foundTransshipmentPoint.get();

            transshipmentAct.setTransshipmentPoint(routeNode);
            transshipmentAct.setDestinationPoint(routeNode);
        }

        EntityUtils.setFieldValue(scope.getChild(PostingDocumentDto.Fields.mtrKsssCode),
                actData.mtrCode(),
                materialTechnicalResources::findByCode,
                true,
                transshipmentAct::setMaterial,
                status,
                messagesBundle);

        if (ImportUtils.isWater(transshipmentAct.getShipmentCondition())) {
            EntityUtils.setFieldValue(scope.getChild(PostingDocumentDto.Acceptance.Fields.acceptanceTankerImo),
                    actData.tankerImo(),
                    tankerCache::find,
                    false,
                    transshipmentAct::setTanker,
                    status,
                    messagesBundle);
        } else {
            transshipmentAct.setTanker(null);
        }

        Uom uom = ImportUtils.getUomBy(
                transshipmentAct.getShipmentCondition(), transshipmentAct.getCargoType(), uomCache);

        mergePositions(
                transshipmentAct, acceptances, dto, routeNodes, uom, uomCache, actData.getCargoType(), status, scope);

        if (transshipmentAct.getPositions().isEmpty() || ImportUtils.isDeleted(transshipmentAct)) {
            status.addValidationError(scope, messagesBundle.getString("missingTransshipmentActPositions"));
            return;
        }

        BigDecimal transshipmentActAmount = ImportUtils.activePositionsStream(transshipmentAct)
                .map(TransshipmentActPosition::getAmount)
                .map(Amount::getValue)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        transshipmentAct.setAmount(new Amount(transshipmentActAmount, uom));

        if (transshipmentActAmount.compareTo(actData.documentValue()) == 0) {
            transshipmentAct.setDocumentValue(actData.documentValue());
        } else {
            transshipmentAct.setDocumentValue(null);
        }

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

            if (dto.getPostingDocument().getVolume() != null) {
                Uom barrelsUom = uomCache.find(KsssCodeConstants.Uom.BARREL).get();
                transshipmentAct.getAdditionalAmounts()
                        .add(new Amount(dto.getPostingDocument().getVolume(), barrelsUom));
            }
        }

        ImportUtils.mergeVolumeWeightRecalculationParams(
                transshipmentAct, dto.getPostingDocument().getQualityIndicators(), uomCache);

        ObjectChangesTracker.ComparedObjectBuilder previousDocs =
                additionalDocumentsChangesTracker.get(transshipmentAct);
        ImportUtils.mergeQualityPassports(transshipmentAct, dto.getPostingDocument().getQualityPassports());

        boolean needToUpAdditionalDocumentsVersion = additionalDocumentsChangesTracker.isModified(previousDocs,
                additionalDocumentsChangesTracker.get(transshipmentAct));
        if (needToUpAdditionalDocumentsVersion) {
            transshipmentAct.setAdditionalDocumentsVersion(Instant.now());
        }
    }

    private TransshipmentAct create(ActData actData, PostingDocumentDtoWrapper dto) {
        TransshipmentAct act = new TransshipmentAct();

        act.setCreator(TransshipmentActCreator.INTEGRATION);
        act.setNumber(actData.number());
        act.setDate(actData.date());
        act.setDeliveryDate(actData.date());
        act.setApproval(new Approval());
        act.setCargoType(CargoType.valueOf(actData.getCargoType().name()));
        act.setShipmentCondition(dto.getShipmentCondition());
        act.setActType(resolveTransshipmentActType(dto.getShipmentCondition()));

        return act;
    }

    private TransshipmentActType resolveTransshipmentActType(ShipmentCondition shipmentCondition) {
        val searchCriteria = TransshipmentActTypeSearchCriteria.builder()
                .actionType(ActionType.RECEIPT)
                .shipmentConditionId(shipmentCondition.getId())
                .outside(false)
                .build();

        return transshipmentActTypes.find(searchCriteria)
                .orElseThrow(() -> new NoSuchElementException(
                        String.format("No act type found with action type %s and shipment condition %s",
                                ActionType.RECEIPT,
                                shipmentCondition.getCode())));
    }

    private void mergePositions(TransshipmentAct transshipmentAct,
                                List<PostingDocumentDto.Acceptance> acceptances,
                                PostingDocumentDtoWrapper dto,
                                List<RouteNode> routeNodes,
                                Uom uom,
                                Cache<String, Uom> uomCache,
                                com.icicall.lukoil.superproject.common.web.cargomovement.CargoType cargoType,
                                Status.Builder<TransshipmentActsWrapper> status,
                                Scope scope) {
        Collection<TransshipmentActPosition> positions = new HashSet<>();
        Collection<TransshipmentActPosition> existedPositions = new HashSet<>(transshipmentAct.getPositions());

        Collection<UUID> destinationPointIds = routeNodes.stream()
                .map(RouteNode::getId)
                .toList();
        boolean water = transshipmentAct.getShipmentCondition().getTransportationType() == TransportationType.WATER;
        boolean oil = transshipmentAct.getCargoType() == CargoType.OIL;

        for (PostingDocumentDto.Acceptance acceptance : acceptances) {
            BigDecimal availableAmount = acceptance.getAcceptanceMass();
            LocalDate searchDateSince = transshipmentAct.getDate()
                    .minusMonths(dto.getPreviousActsSearchDepth());
            String vehicleNumber = water
                    ? null
                    : acceptance.getAcceptanceTransportNumber();
            Integer tankerImo = water
                    ? Integer.parseInt(acceptance.getAcceptanceTankerImo())
                    : null;

            Collection<TransshipmentAct> previousActs = transshipmentActs.getActs(
                    TransshipmentActSearchCriteria.builder()
                            .actionType(ActionType.DISPATCH)
                            .number(acceptance.getIncomingInvoiceNumber())
                            .dateSince(searchDateSince)
                            .actDate(acceptance.getIncomingInvoiceDate())
                            .destinationPointIds(destinationPointIds)
                            .cargoType(cargoType)
                            .shipmentConditionId(transshipmentAct.getShipmentCondition().getId())
                            .vehicleNumber(vehicleNumber)
                            .tankerImo(tankerImo)
                            .onlyActive(true)
                            .build())
                    .stream()
                    .sorted(comparing(TransshipmentAct::getDate, nullsLast(naturalOrder()))
                            .thenComparing(TransshipmentAct::getNumber, nullsLast(naturalOrder()))
                            .thenComparing(TransshipmentAct::getVehicleNumber, nullsLast(naturalOrder()))
                            .thenComparing(s -> s.getMaterial().getId())
                            .thenComparing(a -> a.getAmount().getValue(), nullsLast(naturalOrder())))
                    .toList();

            if (!previousActs.isEmpty()) {
                for (TransshipmentAct previousAct : previousActs) {
                    Iterator<TransshipmentActPosition> positionsIterator = previousAct.getPositions()
                            .stream()
                            .filter(p -> !p.isDeleted())
                            .filter(p -> p.getShipment() != null && p.getInventoryPositionSurplus() == null)
                            .sorted(comparing(
                                        TransshipmentActPosition::getShipment, nullsLast(getShipmentComparator()))
                                    .thenComparing(p -> p.getPreviousTransshipmentAct() != null
                                            ? p.getPreviousTransshipmentAct().getNumber()
                                            : null, nullsLast(naturalOrder()))
                                    .thenComparing(p -> p.getPlanBatch() != null
                                            ? p.getPlanBatch().getId()
                                            : null, nullsLast(naturalOrder()))
                                    .thenComparing(p -> p.getAmount().getValue(), nullsLast(naturalOrder())))
                            .toList()
                            .listIterator();

                    while (positionsIterator.hasNext()) {
                        TransshipmentActPosition transshipmentActPosition = positionsIterator.next();

                        if (availableAmount.signum() < 1) {
                            break;
                        }
                        BigDecimal positionAmount = transshipmentActPosition.getAmount().getValue();

                        if (availableAmount.compareTo(positionAmount) < 0 || !positionsIterator.hasNext()) {
                            positionAmount = availableAmount;
                        }

                        TransshipmentActPosition position = ImportUtils.fillTransshipmentActPosition(existedPositions,
                                transshipmentAct.getCargoType(),
                                transshipmentActPosition.getShipment(),
                                null,
                                previousAct,
                                oil && positions.isEmpty(),
                                null,
                                dto.getPostingDocument().getPostingDocumentId().toString(),
                                positionAmount,
                                uom,
                                oil ? positionAmount : null,
                                oil ? positionAmount : null,
                                oil ? dto.getPostingDocument().getVolume() : null,
                                uomCache);

                        position.setTransshipmentAct(transshipmentAct);
                        existedPositions.remove(position);
                        positions.add(position);
                        availableAmount = availableAmount.subtract(positionAmount);
                    }
                }
            } else {
                ShipmentSearchCriteria searchCriteria = ShipmentSearchCriteria.builder()
                        .shippingDocumentNumber(acceptance.getIncomingInvoiceNumber())
                        .vehicleNumber(vehicleNumber)
                        .tankerImo(tankerImo)
                        .shipmentConditionId(transshipmentAct.getShipmentCondition().getId())
                        .shipmentDateSince(searchDateSince)
                        .shipmentDate(acceptance.getIncomingInvoiceDate())
                        .onlyActive(true)
                        .build();
                List<Shipment> foundShipments = shipments.find(searchCriteria);
                foundShipments.sort(getShipmentComparator());

                Iterator<Shipment> shipmentsIterator = foundShipments.listIterator();

                while (shipmentsIterator.hasNext()) {
                    Shipment shipment = shipmentsIterator.next();

                    if (availableAmount.signum() < 1) {
                        break;
                    }

                    BigDecimal positionAmount = shipment.getWeight();

                    if (availableAmount.compareTo(positionAmount) < 0 || !shipmentsIterator.hasNext()) {
                        positionAmount = availableAmount;
                    }

                    TransshipmentActPosition position = ImportUtils.fillTransshipmentActPosition(existedPositions,
                            transshipmentAct.getCargoType(),
                            shipment,
                            null,
                            null,
                            oil && positions.isEmpty(),
                            null,
                            dto.getPostingDocument().getPostingDocumentId().toString(),
                            positionAmount,
                            uom,
                            oil ? positionAmount : null,
                            oil ? positionAmount : null,
                            oil ? dto.getPostingDocument().getVolume() : null,
                            uomCache);

                    position.setTransshipmentAct(transshipmentAct);
                    existedPositions.remove(position);
                    positions.add(position);
                    availableAmount = availableAmount.subtract(positionAmount);
                }
            }

            if (availableAmount.signum() > 0) {
                status.addWarning(scope, messagesBundle.getString("postingDocumentAcceptanceMassNotFullyDistributed"));
            }
        }

        transshipmentAct.getPositions()
                .forEach(position -> {
                    if (!positions.contains(position)) {
                        position.setDeleted(true);
                    }
                });

        positions.forEach(position -> transshipmentAct.getPositions().add(position));
    }

    private Comparator<Shipment> getShipmentComparator() {
        return comparing(Shipment::getShipmentDate, nullsLast(naturalOrder()))
                .thenComparing(Shipment::getWaybillNumber, nullsLast(naturalOrder()))
                .thenComparing(Shipment::getVehicleNumber, nullsLast(naturalOrder()))
                .thenComparing(s -> s.getMaterialTechnicalResource().getId())
                .thenComparing(Shipment::getWeight, nullsLast(naturalOrder()));
    }
}
