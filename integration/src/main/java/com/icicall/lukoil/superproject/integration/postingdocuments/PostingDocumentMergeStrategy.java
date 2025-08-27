package com.icicall.lukoil.superproject.integration.postingdocuments;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResources;
import com.icicall.lukoil.superproject.application.shipments.Shipments;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubs;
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
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.AdditionalDocument;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.AdditionalDocumentType;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActType;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.VolumeWeightRecalculationParam;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.data.util.Optionals;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator.DENSITY_20;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator.MASS_FRACTION_CHLORINE_SALTS;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator.MASS_FRACTION_CHLORINE_SALTS_MG;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator.MASS_FRACTION_SEDIMENTS;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator.MASS_FRACTION_SULFUR;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator.MASS_FRACTION_WATER;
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

    @Override
    public void merge(PostingDocumentDtoWrapper dto,
                      TransshipmentActsWrapper entity,
                      Status.Builder<TransshipmentActsWrapper> status) {
        Cache<String, Uom> uomsCache = new Cache<>(code -> uoms.findByCode(code).orElseThrow());
        dto.getActs()
                .forEach((actData, acceptances) -> merge(entity, actData, acceptances, dto, uomsCache, status));
    }

    private void merge(TransshipmentActsWrapper transshipmentActsWrapper,
                       PostingDocumentDtoWrapper.ActData actData,
                       List<PostingDocumentDto.Acceptance> acceptances,
                       PostingDocumentDtoWrapper dto,
                       Cache<String, Uom> uomsCache,
                       Status.Builder<TransshipmentActsWrapper> status) {
        Optional<TransshipmentAct> found = transshipmentActsWrapper.find(actData);
        TransshipmentAct transshipmentAct;

        if (found.isPresent()) {
            transshipmentAct = found.get();

            boolean deletedTransshipmentAct = isDeleted(transshipmentAct);

            if (transshipmentAct.getApproval().getStatus() == Approval.Status.APPROVED) {
                if (dto.isDeleted() && deletedTransshipmentAct) {
                    status.addInfo(format(messagesBundle.getString("transshipmentActIsAlreadyDeleted"),
                            actData.number(),
                            actData.date()));
                    transshipmentActsWrapper.remove(actData);
                } else {
                    status.addValidationError(PostingDocumentDto.Fields.acceptances,
                            format(messagesBundle.getString("transshipmentActIsAlreadyApproved"),
                                    actData.number(),
                                    actData.date()));
                }
                return;
            }

            if (dto.isDeleted() && !deletedTransshipmentAct) {
                transshipmentAct.getPositions()
                        .forEach(p -> p.setDeleted(true));
                return;
            }

            if (!dto.isDeleted() && deletedTransshipmentAct) {
                transshipmentAct = create(actData, dto);
                transshipmentActsWrapper.add(actData, transshipmentAct);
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

        List<RouteNode> routeNodes = transportHubs.findRouteNodesFor(dto.getTransportHub().getId(),
                dto.getShipmentCondition().getTransportationType().name(),
                dto.getCargoType().name());

        Optional<RouteNode> foundTransshipmentPoint = Optionals.firstNonEmpty(
                () -> Optional.ofNullable(dto.getTransshipmentPoint()),
                () -> routeNodes.stream().findFirst());
        if (foundTransshipmentPoint.isEmpty()) {
            status.addValidationError(PostingDocumentDto.Fields.acceptances,
                    format(messagesBundle.getString("missingTransshipmentPointForTransshipmentAct"),
                            actData.number(),
                            actData.date()));
        } else {
            RouteNode routeNode = foundTransshipmentPoint.get();

            transshipmentAct.setTransshipmentPoint(routeNode);
            transshipmentAct.setDestinationPoint(routeNode);
        }

        EntityUtils.setFieldValue(PostingDocumentDto.Fields.mtrKsssCode,
                dto.getPostingDocument().getMtrKsssCode(),
                materialTechnicalResources::findByCode,
                true,
                transshipmentAct::setMaterial,
                status,
                messagesBundle);

        Uom uom = getUomBy(transshipmentAct.getShipmentCondition(), transshipmentAct.getCargoType(), uomsCache);

        mergePositions(transshipmentAct, acceptances, dto, routeNodes, uom, uomsCache, status);

        if (transshipmentAct.getPositions().isEmpty() || isDeleted(transshipmentAct)) {
            status.addValidationError(PostingDocumentDto.Fields.acceptances,
                    format(messagesBundle.getString("missingTransshipmentActPositions"),
                    transshipmentAct.getNumber(),
                    transshipmentAct.getDate()));
            return;
        }

        BigDecimal transshipmentActAmount = activePositionsStream(transshipmentAct)
                .map(TransshipmentActPosition::getAmount)
                .map(Amount::getValue)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        transshipmentAct.setAmount(buildAmount(transshipmentActAmount, uom));

        if (transshipmentActAmount.compareTo(dto.getPostingDocument().getMass()) == 0) {
            transshipmentAct.setDocumentValue(dto.getPostingDocument().getMass());
        }

        transshipmentAct.getAdditionalAmounts().clear();

        if (transshipmentAct.getCargoType() == CargoType.OIL) {
            Uom tonGrossUom = uomsCache.find(KsssCodeConstants.Uom.TON_GROSS).get();
            BigDecimal volumeTonGross = sumPositionAdditionalAmounts(transshipmentAct, tonGrossUom, null);
            if (volumeTonGross != null) {
                transshipmentAct.getAdditionalAmounts()
                        .add(buildAmount(volumeTonGross, tonGrossUom));
            }

            Uom tonUom = uomsCache.find(KsssCodeConstants.Uom.TON).get();
            BigDecimal volumeTonGost = sumPositionAdditionalAmounts(transshipmentAct, tonUom, null);
            if (volumeTonGost != null) {
                transshipmentAct.getAdditionalAmounts()
                        .add(buildAmount(volumeTonGost, tonUom));
            }

            if (dto.getPostingDocument().getVolume() != null) {
                Uom barrelsUom = uomsCache.find(KsssCodeConstants.Uom.BARREL).get();
                transshipmentAct.getAdditionalAmounts()
                        .add(buildAmount(dto.getPostingDocument().getVolume(), barrelsUom));
            }
        }

        mergeVolumeWeightRecalculationParams(transshipmentAct,
                dto.getPostingDocument().getQualityIndicators(),
                uomsCache);
        mergeQualityPassports(transshipmentAct, dto.getPostingDocument().getQualityPassports(), status);
    }

    private TransshipmentAct create(PostingDocumentDtoWrapper.ActData actData, PostingDocumentDtoWrapper dto) {
        TransshipmentAct act = new TransshipmentAct();

        //TODO: get rid!
        act.setOperation(Operation.RECEIPT);

        act.setCreator(TransshipmentActCreator.INTEGRATION);
        act.setNumber(actData.number());
        act.setDate(actData.date());
        act.setDeliveryDate(actData.date());
        act.setApproval(new Approval());
        act.setCargoType(CargoType.valueOf(dto.getCargoType().name()));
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

    private boolean isDeleted(TransshipmentAct transshipmentAct) {
        return !transshipmentAct.getPositions().isEmpty()
                && transshipmentAct.getPositions()
                        .stream()
                        .allMatch(TransshipmentActPosition::isDeleted);
    }

    private Uom getUomBy(ShipmentCondition shipmentCondition, CargoType cargoType, Cache<String, Uom> uomCache) {
        boolean oilSeaShipment = cargoType == CargoType.OIL
                && shipmentCondition != null
                && KsssCodeConstants.ShipmentCondition.SEA.equals(shipmentCondition.getCode());
        return oilSeaShipment
                ? uomCache.find(KsssCodeConstants.Uom.TON_ASTM).get()
                : uomCache.find(KsssCodeConstants.Uom.TON).get();
    }

    private void mergePositions(TransshipmentAct transshipmentAct,
                                List<PostingDocumentDto.Acceptance> acceptances,
                                PostingDocumentDtoWrapper dto,
                                List<RouteNode> routeNodes,
                                Uom uom,
                                Cache<String, Uom> uomsCache,
                                Status.Builder<TransshipmentActsWrapper> status) {
        Collection<TransshipmentActPosition> positions = new HashSet<>();
        Collection<UUID> destinationPointIds = routeNodes.stream()
                .map(RouteNode::getId)
                .toList();
        boolean water = transshipmentAct.getShipmentCondition().getTransportationType() == TransportationType.WATER;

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
                            .cargoType(dto.getCargoType())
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
                    List<TransshipmentActPosition> pos = previousAct.getPositions()
                            .stream()
                            .filter(p -> !p.isDeleted())
                            .filter(p -> p.getShipment() != null && p.getInventoryPositionSurplus() == null)
                            .filter(p -> p.getContainerNumber() == null)
                            .sorted(comparing(p -> p.getAmount().getValue(), nullsLast(naturalOrder())))
                            .toList();
                    for (TransshipmentActPosition transshipmentActPosition : pos) {
                        if (availableAmount.signum() < 1) {
                            break;
                        }
                        BigDecimal positionAmount = transshipmentActPosition.getAmount().getValue();

                        if (availableAmount.compareTo(positionAmount) < 0) {
                            positionAmount = availableAmount;
                        }

                        TransshipmentActPosition position = fillTransshipmentActPosition(transshipmentAct,
                                transshipmentActPosition.getShipment(),
                                previousAct,
                                transshipmentAct.getCargoType() == CargoType.OIL && positions.isEmpty(),
                                positionAmount,
                                acceptance.getPostingDocument().getVolume(),
                                uom,
                                uomsCache);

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
                foundShipments.sort(comparing(Shipment::getShipmentDate, nullsLast(naturalOrder()))
                        .thenComparing(Shipment::getWaybillNumber, nullsLast(naturalOrder()))
                        .thenComparing(Shipment::getVehicleNumber, nullsLast(naturalOrder()))
                        .thenComparing(s -> s.getMaterialTechnicalResource().getId())
                        .thenComparing(Shipment::getWeight, nullsLast(naturalOrder())));
                for (Shipment shipment : foundShipments) {
                    if (availableAmount.signum() < 1) {
                        break;
                    }

                    BigDecimal positionAmount = shipment.getWeight();

                    if (availableAmount.compareTo(positionAmount) < 0) {
                        positionAmount = availableAmount;
                    }

                    TransshipmentActPosition position = fillTransshipmentActPosition(transshipmentAct,
                            shipment,
                            null,
                            transshipmentAct.getCargoType() == CargoType.OIL && positions.isEmpty(),
                            positionAmount,
                            acceptance.getPostingDocument().getVolume(),
                            uom,
                            uomsCache);
                    positions.add(position);
                    availableAmount = availableAmount.subtract(positionAmount);
                }
            }

            if (availableAmount.signum() > 0) {
                status.addWarning(format(
                        messagesBundle.getString("postingDocumentAcceptanceMassNotFullyDistributed"),
                        transshipmentAct.getNumber(),
                        transshipmentAct.getDate()));
            }
        }

        transshipmentAct.getPositions()
                .forEach(position -> {
                    if (!positions.contains(position)) {
                        position.setDeleted(true);
                    }
                });
    }

    private TransshipmentActPosition fillTransshipmentActPosition(TransshipmentAct transshipmentAct,
                                                                  Shipment shipment,
                                                                  TransshipmentAct previousAct,
                                                                  boolean primaryPosition,
                                                                  BigDecimal amount,
                                                                  BigDecimal barrelAmount,
                                                                  Uom uom,
                                                                  Cache<String, Uom> uomsCache) {
        TransshipmentActPosition position = getTransshipmentActPosition(transshipmentAct, previousAct, shipment);
        position.setPrimaryPosition(primaryPosition);

        position.setPreviousTransshipmentAct(previousAct);
        position.setShipment(shipment);
        position.setCustomsCargoDeclaration(position.getShipment().getCcd());

        position.setAmount(buildAmount(amount, uom));

        position.getAdditionalAmounts().clear();

        if (transshipmentAct.getCargoType() == CargoType.OIL) {
            Uom tonGrossUom = uomsCache.find(KsssCodeConstants.Uom.TON_GROSS).get();
            position.getAdditionalAmounts()
                    .add(buildAmount(amount, tonGrossUom));

            Uom tonUom = uomsCache.find(KsssCodeConstants.Uom.TON).get();
            position.getAdditionalAmounts()
                    .add(buildAmount(amount, tonUom));

            if (barrelAmount != null) {
                Uom barrelsUom = uomsCache.find(KsssCodeConstants.Uom.BARREL).get();
                position.getAdditionalAmounts()
                        .add(buildAmount(barrelAmount, barrelsUom));
            }
        }

        return position;
    }

    private TransshipmentActPosition getTransshipmentActPosition(TransshipmentAct entity,
                                                                 TransshipmentAct previousAct,
                                                                 Shipment shipment) {
        return entity.getPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .filter(p -> p.getShipment() != null && p.getInventoryPositionSurplus() == null)
                .filter(p -> p.getContainerNumber() == null)
                .filter(p -> Objects.equals(p.getShipment().getId(), shipment.getId())
                        && (previousAct == null
                                || Objects.equals(p.getPreviousTransshipmentAct().getId(), previousAct.getId())))
                .findFirst()
                .orElseGet(() -> {
                    TransshipmentActPosition newPosition = new TransshipmentActPosition();

                    newPosition.setTransshipmentAct(entity);
                    entity.getPositions()
                            .add(newPosition);

                    return newPosition;
                });
    }

    private BigDecimal sumPositionAdditionalAmounts(TransshipmentAct entity,
                                                    @NonNull Uom uom,
                                                    BigDecimal defaultValue) {
        return activePositionsStream(entity)
                .map(pos -> findAmount(pos.getAdditionalAmounts(), uom, defaultValue))
                .filter(Objects::nonNull)
                .reduce(BigDecimal::add)
                .orElse(defaultValue);
    }

    private Stream<TransshipmentActPosition> activePositionsStream(TransshipmentAct transshipmentAct) {
        return transshipmentAct.getPositions()
                .stream()
                .filter(p -> !p.isDeleted());
    }

    private BigDecimal findAmount(Collection<Amount> amounts, Uom uom, BigDecimal defaultValue) {
        return amounts.stream()
                .filter(amount -> Objects.equals(uom, amount.getUom()))
                .findAny()
                .map(Amount::getValue)
                .orElse(defaultValue);
    }

    private Amount buildAmount(BigDecimal value, Uom uom) {
        return new Amount(value, uom);
    }

    private void mergeVolumeWeightRecalculationParams(TransshipmentAct entity,
                                                      PostingDocumentDto.QualityIndicators qualityIndicators,
                                                      Cache<String, Uom> uomsCache) {
        if (qualityIndicators != null) {
            if (qualityIndicators.getDensity20() != null) {
                fillVolumeWeightRecalculationParam(getVolumeWeightRecalculationParam(entity, DENSITY_20),
                        qualityIndicators.getDensity20(),
                        uomsCache.find(KsssCodeConstants.Uom.GRAM_PER_CUBIC_CENTIMETER).get());
            }
            if (qualityIndicators.getMassFractionWater() != null) {
                fillVolumeWeightRecalculationParam(getVolumeWeightRecalculationParam(entity, MASS_FRACTION_WATER),
                        qualityIndicators.getMassFractionWater(),
                        null);
            }
            if (qualityIndicators.getMassFractionSediments() != null) {
                fillVolumeWeightRecalculationParam(getVolumeWeightRecalculationParam(entity, MASS_FRACTION_SEDIMENTS),
                        qualityIndicators.getMassFractionSediments(),
                        null);
            }
            if (qualityIndicators.getMassFractionSulfur() != null) {
                fillVolumeWeightRecalculationParam(getVolumeWeightRecalculationParam(entity, MASS_FRACTION_SULFUR),
                        qualityIndicators.getMassFractionSulfur(),
                        null);
            }
            if (qualityIndicators.getMassFractionChlorineSalts() != null) {
                fillVolumeWeightRecalculationParam(
                        getVolumeWeightRecalculationParam(entity, MASS_FRACTION_CHLORINE_SALTS),
                        qualityIndicators.getMassFractionChlorineSalts(),
                        null);
            }
            if (qualityIndicators.getMassFractionChlorineSaltsMg() != null) {
                fillVolumeWeightRecalculationParam(
                        getVolumeWeightRecalculationParam(entity, MASS_FRACTION_CHLORINE_SALTS_MG),
                        qualityIndicators.getMassFractionChlorineSaltsMg(),
                        null);
            }
        }
    }

    private VolumeWeightRecalculationParam getVolumeWeightRecalculationParam(
            TransshipmentAct entity, @NonNull OilQualityIndicator qualityIndicator) {
        return entity.getVolumeWeightRecalculationParams()
                .stream()
                .filter(v -> v.getQualityIndicator() == qualityIndicator)
                .findFirst()
                .orElseGet(() -> {
                    VolumeWeightRecalculationParam param = new VolumeWeightRecalculationParam();
                    param.setQualityIndicator(qualityIndicator);

                    param.setTransshipmentAct(entity);
                    entity.getVolumeWeightRecalculationParams()
                            .add(param);

                    return param;
                });
    }

    private void fillVolumeWeightRecalculationParam(VolumeWeightRecalculationParam param,
                                                    BigDecimal value,
                                                    Uom uom) {
        param.setValue(value);
        param.setStringValue(null);
        param.setUom(uom);
    }

    private void mergeQualityPassports(TransshipmentAct entity,
                                       List<PostingDocumentDto.QualityPassport> qualityPassports,
                                       Status.Builder<TransshipmentActsWrapper> status) {
        if (qualityPassports.isEmpty()) {
            entity.getAdditionalDocuments()
                    .removeIf(d -> d.getType() == AdditionalDocumentType.QUALITY_CERTIFICATE);
        } else if (qualityPassports.size() > 1) {
            status.addWarning(format(
                    messagesBundle.getString("tooManyQualityPassportsForTransshipmentAct"),
                    entity.getNumber(),
                    entity.getDate()));
        } else {
            PostingDocumentDto.QualityPassport qualityPassport = qualityPassports.get(0);

            AdditionalDocument qualityPassportEntity = getQualityPassport(entity);
            qualityPassportEntity.setNumber(qualityPassport.getQualityPassportNumber());
            qualityPassportEntity.setDate(qualityPassport.getQualityPassportDate());
            qualityPassportEntity.setStampDate(null);
            qualityPassportEntity.setOriginalsNumber(null);
        }
    }

    private AdditionalDocument getQualityPassport(TransshipmentAct entity) {
        return entity.getAdditionalDocuments()
                .stream()
                .filter(v -> v.getType() == AdditionalDocumentType.QUALITY_CERTIFICATE)
                .findFirst()
                .orElseGet(() -> {
                    AdditionalDocument newDocument = new AdditionalDocument();
                    newDocument.setType(AdditionalDocumentType.QUALITY_CERTIFICATE);

                    newDocument.setTransshipmentAct(entity);
                    entity.getAdditionalDocuments()
                            .add(newDocument);

                    return newDocument;
                });
    }
}
