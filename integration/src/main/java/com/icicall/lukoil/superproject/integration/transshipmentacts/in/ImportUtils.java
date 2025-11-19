package com.icicall.lukoil.superproject.integration.transshipmentacts.in;

import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodes;
import com.icicall.lukoil.superproject.application.tankers.Tankers;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActMapper;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.uoms.Uoms;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.common.utils.Cache;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.enums.TransportationType;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.AdditionalDocument;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.AdditionalDocumentType;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.QualityIndicator;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPositionCode;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.VolumeWeightRecalculationParam;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import lombok.NonNull;
import lombok.experimental.UtilityClass;
import lombok.val;
import org.springframework.data.util.Pair;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.domain.main.EntityCodeType.LTSM;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.QualityIndicator.DENSITY_20;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.QualityIndicator.MASS_FRACTION_CHLORINE_SALTS;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.QualityIndicator.MASS_FRACTION_CHLORINE_SALTS_MG;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.QualityIndicator.MASS_FRACTION_SEDIMENTS;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.QualityIndicator.MASS_FRACTION_SULFUR;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.QualityIndicator.MASS_FRACTION_WATER;
import static java.text.MessageFormat.format;
import static java.util.stream.Collectors.toCollection;

@UtilityClass
public class ImportUtils {

    public Cache<String, Uom> buildUomCache(Uoms uoms) {
        return new Cache<>(code -> uoms.findByCode(code).orElseThrow());
    }

    public Cache<String, RouteNode> buildRouteNodeCache(RouteNodes routeNodes) {
        return new Cache<>(code -> routeNodes.findByCode(code).orElseThrow());
    }

    public Cache<String, Tanker> buildTankerCache(Tankers tankers) {
        return new Cache<>(imo -> tankers.find(TankerSearchCriteria.builder()
                        .imo(imo)
                        .build())
                .orElseThrow());
    }

    public Uom getUomBy(ShipmentCondition shipmentCondition, CargoType cargoType, Cache<String, Uom> uomCache) {
        return cargoType == CargoType.OIL && isSea(shipmentCondition)
                ? uomCache.find(KsssCodeConstants.Uom.TON_ASTM).get()
                : uomCache.find(KsssCodeConstants.Uom.TON).get();
    }

    private boolean isSea(ShipmentCondition shipmentCondition) {
        return shipmentCondition != null && KsssCodeConstants.ShipmentCondition.SEA.equals(shipmentCondition.getCode());
    }

    public boolean isWater(ShipmentCondition shipmentCondition) {
        return shipmentCondition != null && shipmentCondition.getTransportationType() == TransportationType.WATER;
    }

    public boolean isDeleted(TransshipmentAct transshipmentAct) {
        return !transshipmentAct.getPositions().isEmpty()
                && transshipmentAct.getPositions()
                        .stream()
                        .allMatch(TransshipmentActPosition::isDeleted);
    }

    public Stream<TransshipmentActPosition> activePositionsStream(TransshipmentAct transshipmentAct) {
        return transshipmentAct.getPositions()
                .stream()
                .filter(p -> !p.isDeleted());
    }

    public BigDecimal sumPositionAdditionalAmounts(TransshipmentAct transshipmentAct,
                                                   @NonNull Uom uom,
                                                   BigDecimal defaultValue) {
        return activePositionsStream(transshipmentAct)
                .map(pos -> findAmount(pos.getAdditionalAmounts(), uom))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .reduce(BigDecimal::add)
                .orElse(defaultValue);
    }

    private Optional<BigDecimal> findAmount(Collection<Amount> amounts, Uom uom) {
        return amounts.stream()
                .filter(amount -> Objects.equals(uom, amount.getUom()))
                .findAny()
                .map(Amount::getValue);
    }

    public void mergeVolumeWeightRecalculationParams(TransshipmentAct entity,
                                                     QualityIndicators qualityIndicators,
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

    private VolumeWeightRecalculationParam getVolumeWeightRecalculationParam(TransshipmentAct entity,
                                                                     @NonNull QualityIndicator qualityIndicator) {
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

    private void fillVolumeWeightRecalculationParam(VolumeWeightRecalculationParam param, BigDecimal value, Uom uom) {
        param.setValue(value);
        param.setStringValue(null);
        param.setUom(uom);
    }

    public void mergeQualityPassports(TransshipmentAct entity, Collection<QualityPassport> qualityPassports) {
        Function<QualityPassport, AdditionalDocument> mapper = qualityPassport -> {
            AdditionalDocument qualityPassportEntity = new AdditionalDocument();

            qualityPassportEntity.setType(AdditionalDocumentType.QUALITY_CERTIFICATE);
            qualityPassportEntity.setNumber(qualityPassport.getQualityPassportNumber());
            qualityPassportEntity.setDate(qualityPassport.getQualityPassportDate());
            qualityPassportEntity.setStampDate(null);
            qualityPassportEntity.setOriginalsNumber(null);

            return qualityPassportEntity;
        };

        mergeAdditionalDocuments(entity, qualityPassports, AdditionalDocumentType.QUALITY_CERTIFICATE, mapper);
    }

    public void mergeCargoManifestStampDate(TransshipmentAct entity, Collection<LocalDate> cargoManifestStampDates) {
        val defaultNumber = getAdditionalDocumentDefaultNumber();

        Function<LocalDate, AdditionalDocument> mapper = date -> {
            AdditionalDocument cargoManifestStampDate = new AdditionalDocument();

            cargoManifestStampDate.setType(AdditionalDocumentType.CARGO_MANIFEST_STAMP_DATE);
            cargoManifestStampDate.setNumber(defaultNumber);
            cargoManifestStampDate.setDate(date);
            cargoManifestStampDate.setStampDate(date);
            cargoManifestStampDate.setOriginalsNumber(null);

            return cargoManifestStampDate;
        };

        mergeAdditionalDocuments(
                entity, cargoManifestStampDates, AdditionalDocumentType.CARGO_MANIFEST_STAMP_DATE, mapper);
    }

    public void mergeLoadingInstructions(TransshipmentAct entity,
                                         Collection<Pair<String, LocalDate>> loadingInstructions) {
        Function<Pair<String, LocalDate>, AdditionalDocument> mapper = documentInfo -> {
            AdditionalDocument loadingInstruction = new AdditionalDocument();

            loadingInstruction.setType(AdditionalDocumentType.LOADING_ORDER);
            loadingInstruction.setNumber(documentInfo.getFirst());
            loadingInstruction.setDate(documentInfo.getSecond());
            loadingInstruction.setStampDate(documentInfo.getSecond());
            loadingInstruction.setOriginalsNumber(null);

            return loadingInstruction;
        };

        mergeAdditionalDocuments(entity, loadingInstructions, AdditionalDocumentType.LOADING_ORDER, mapper);
    }

    private <T> void mergeAdditionalDocuments(TransshipmentAct entity,
                                              Collection<T> additionalDocuments,
                                              AdditionalDocumentType type,
                                              Function<T, AdditionalDocument> mapper) {
        Collection<AdditionalDocument> existed = entity.getAdditionalDocuments()
                .stream()
                .filter(d -> d.getType() == type)
                .collect(toCollection(ArrayList::new));

        if (!CollectionUtils.isEmpty(additionalDocuments)) {
            for (T doc : additionalDocuments) {
                AdditionalDocument docInfo = mapper.apply(doc);
                AdditionalDocument additionalDocument = ensureAdditionalDocument(existed, docInfo, entity);

                existed.remove(additionalDocument);
            }
        }

        entity.getAdditionalDocuments().removeIf(existed::contains);
    }

    private AdditionalDocument ensureAdditionalDocument(Collection<AdditionalDocument> additionalDocuments,
                                                        AdditionalDocument additionalDocument,
                                                        TransshipmentAct entity) {
        return additionalDocuments.stream()
                .filter(d -> d.getType() == additionalDocument.getType()
                        && Objects.equals(d.getDate(), additionalDocument.getDate())
                        && Objects.equals(d.getNumber(), additionalDocument.getNumber()))
                .findFirst()
                .orElseGet(() -> {
                    additionalDocument.setTransshipmentAct(entity);
                    entity.getAdditionalDocuments()
                            .add(additionalDocument);

                    return additionalDocument;
                });
    }

    private String getAdditionalDocumentDefaultNumber() {
        return ResourceBundle.getBundle("com.icicall.lukoil.superproject.application.TransshipmentActs")
                .getString("withoutNumber");
    }

    public TransshipmentActPosition fillTransshipmentActPosition(
            @NonNull Collection<TransshipmentActPosition> existedPositions,
            CargoType cargoType,
            Shipment shipment,
            String containerNumber,
            PlanBatch planBatch,
            TransshipmentAct previousAct,
            boolean primaryPosition,
            String customsCargoDeclaration,
            @NonNull String inboundCode,
            BigDecimal amountNet,
            Uom uom,
            BigDecimal amountGross,
            BigDecimal amountTon,
            BigDecimal barrelAmount,
            Cache<String, Uom> uomCache) {
        TransshipmentActPosition position = getTransshipmentActPosition(existedPositions,
                cargoType,
                previousAct,
                shipment,
                containerNumber,
                planBatch);

        position.setPrimaryPosition(primaryPosition);
        position.setPreviousTransshipmentAct(previousAct);
        position.setShipment(shipment);
        position.setContainerNumber(containerNumber);

        if (planBatch != null) {
            position.setPlanBatch(planBatch);
        }

        if (StringUtils.hasText(customsCargoDeclaration)) {
            position.setCustomsCargoDeclaration(customsCargoDeclaration);
        } else if (position.getShipment() != null) {
            position.setCustomsCargoDeclaration(position.getShipment().getCcd());
        }

        position.setAmount(new Amount(amountNet, uom));

        //TODO: refactor
        position.getAdditionalAmounts().clear();

        if (amountGross != null) {
            Uom tonGrossUom = uomCache.find(KsssCodeConstants.Uom.TON_GROSS).get();
            position.getAdditionalAmounts()
                    .add(new Amount(amountGross, tonGrossUom));
        }

        if (amountTon != null) {
            Uom tonUom = uomCache.find(KsssCodeConstants.Uom.TON).get();
            position.getAdditionalAmounts()
                    .add(new Amount(amountTon, tonUom));
        }

        if (barrelAmount != null) {
            Uom barrelsUom = uomCache.find(KsssCodeConstants.Uom.BARREL).get();
            position.getAdditionalAmounts()
                    .add(new Amount(barrelAmount, barrelsUom));
        }

        TransshipmentActPositionCode code = position.findCode(LTSM)
                .orElseGet(() -> {
                    TransshipmentActPositionCode created = new TransshipmentActPositionCode();
                    created.setPosition(position);
                    created.setType(LTSM);
                    position.getExternalCodes()
                            .add(created);

                    return created;
                });
        code.setValue(inboundCode);

        return position;
    }

    private TransshipmentActPosition getTransshipmentActPosition(
            @NonNull Collection<TransshipmentActPosition> existedPositions,
            CargoType cargoType,
            TransshipmentAct previousAct,
            Shipment shipment,
            String containerNumber,
            PlanBatch planBatch) {
        return existedPositions.stream()
                .filter(p -> !p.isDeleted())
                .filter(p -> ((cargoType == CargoType.OIL
                                    && (planBatch == null || Objects.equals(p.getPlanBatch(), planBatch)))
                                || (Objects.equals(p.getShipment().getId(), shipment.getId())
                                        && Objects.equals(p.getContainerNumber(), containerNumber)))
                        && (previousAct == null
                                || Objects.equals(p.getPreviousTransshipmentAct().getId(), previousAct.getId())))
                .findFirst()
                .orElseGet(TransshipmentActPosition::new);
    }

    public void deleteActs(Collection<TransshipmentAct> actsToDelete,
                           Status.Builder<TransshipmentActsWrapper> status,
                           TransshipmentActService service,
                           TransshipmentActMapper mapper,
                           ResourceBundle messagesBundle) {
        for (TransshipmentAct act : actsToDelete) {
            if (service.hasLinkedDocuments(act.getId())) {
                String fieldName = format(messagesBundle.getString("transshipmentActData"),
                        act.getNumber(),
                        act.getDate(),
                        ", id " + act.getId().toString());
                status.addValidationError(
                        fieldName, messagesBundle.getString("unableToDeleteActWithLinkedDocument"));
                continue;
            }

            TransshipmentActDto actDto = mapper.mapToDto(act);
            actDto.getPositions().forEach(p -> p.setDeleted(true));

            RequestResult<TransshipmentActDto> requestResult =
                    service.save(actDto, KsssCodeConstants.Counterparties.LUKOIL_COUNTERPARTY_CODE);
            if (requestResult.isFailure()) {
                String message = requestResult.getMessages()
                        .stream()
                        .filter(StringUtils::hasText)
                        .map(messagesBundle::getString)
                        .collect(Collectors.joining("; "));
                String fieldName = format(messagesBundle.getString("transshipmentActData"),
                        act.getNumber(),
                        act.getDate(),
                        ", id " + act.getId().toString());
                status.addValidationError(fieldName, message);
            }
        }
    }
}
