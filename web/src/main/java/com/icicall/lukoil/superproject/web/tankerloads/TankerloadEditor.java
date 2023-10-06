package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.LoadType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.CargoAcceptanceTypeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentTypeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.NotifyPartyDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.utils.AmountUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TankerloadEditor implements EditorController<TankerloadDto> {
    private static final String DEFAULT_CONSIGNEE_VALUE = "TO THE ORDER OF ";
    private static final String DEFAULT_SIGNING_CONDITIONS_VALUE =
            "EACH ORIGINAL TO BE ORIGINALLY SIGNED BY MASTER OR AGENTS AND SHOWING VESSEL'S STAMP";
    private static final String DEFAULT_FREIGHT_CONDITIONS_VALUE = "\"FREIGHT PAYABLE AS PER CHAR\"";
    private static final String DEFAULT_ADDRESSEE = "Mr. A. ZASHIHIN";

    final TankerloadService tankerloadService;
    final UomService uomService;
    final CounterpartyService counterpartyService;
    final User user;
    final LoadingInstructionEditor loadingInstructionEditor;
    final ResourceBundle applicationBundle;
    final ResourceBundle messagesBundle;

    @Getter
    TankerloadDto tankerload;

    @Getter
    List<TankerloadPlanBatchDto> tankerloadPlanBatches = new ArrayList<>();
    @Getter
    List<LoadingInstructionRow> loadingInstructionsRows = new ArrayList<>();

    @Getter
    LocalDate actualLoadingDate;

    @Getter
    @Setter
    BigDecimal plannedGrossLoadingVolumeTon;

    @Getter
    @Setter
    BigDecimal plannedNetLoadingVolumeTon;

    @Getter
    BigDecimal actualLoadingVolumeTon;

    @Getter
    @Setter
    BigDecimal actualLoadingVolumeBarrel;

    @Getter
    @Setter
    PlanBatchDto planBatch;

    @Getter
    LoadingStatus loadingStatus = LoadingStatus.AWAITING;

    @Override
    public void prepare(TankerloadDto tankerload) {
        this.tankerload = tankerload;

        fillActualLoadingData();
        fillVolumes();
        fillPlanBatchTankerloads();
        fillLoadingInstructionsTable();

        String elementId = "tankerloadEditorForm:tankerloadEditor:tankerLoadTabs:closeInstructionEditorButton";
        String request = "if(document.getElementById('" + elementId + "')){"
                + "document.getElementById('" + elementId + "').click();}";
        Ajax.oncomplete(request);
    }

    @Override
    public void save() {
        saveVolumes();
        saveLoadingInstructions();
        tankerloadService.save(tankerload);
    }

    private void fillActualLoadingData() {
        actualLoadingDate = null;
        actualLoadingVolumeTon = null;
        loadingStatus = LoadingStatus.AWAITING;

        if (tankerload.getId() == null) {
            return;
        }

        tankerloadService.getActualLoadingData(tankerload.getId())
                .ifPresent(actualLoadingData -> {
                    actualLoadingDate = actualLoadingData.getActualLoadingDate();
                    actualLoadingVolumeTon = actualLoadingData.getShippedVolume();
                    loadingStatus = actualLoadingData.getLoadingStatus();
                });
    }

    private void fillVolumes() {
        plannedGrossLoadingVolumeTon = AmountUtils.getVolumeByUomKsssCode(tankerload.getPlannedGrossLoadingVolume(),
                KsssCodeConstants.Uom.TON);
        plannedNetLoadingVolumeTon = AmountUtils.getVolumeByUomKsssCode(tankerload.getPlannedNetLoadingVolume(),
                KsssCodeConstants.Uom.TON);
    }

    private void fillPlanBatchTankerloads() {
        if (CollectionUtils.isEmpty(tankerload.getTankerloadPositions())) {
            tankerloadPlanBatches = new ArrayList<>();
            return;
        }

        tankerloadPlanBatches = tankerload.getTankerloadPositions().stream()
                .map(p -> new TankerloadPlanBatchDto(p.getPlanBatch(), p.getNetVolume()))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public void onTableBuyerChange(LoadingInstructionRow row) {
        if (loadingInstructionsRows.stream()
                .map(LoadingInstructionRow::getBuyer)
                .filter(b -> b.equals(row.getBuyer()))
                .count() > 1) {
            Toasts.showError(messagesBundle.getString("buyerHasAlreadyBeenSpecified"));
            row.setBuyer(null);
        }
    }

    private void fillLoadingInstructionsTable() {
        loadingInstructionsRows.clear();

        List<CounterpartyDto> uniqueSortedBuyers = tankerload.getTankerloadPositions().stream()
                .map(TankerloadPositionDto::getPlanBatch)
                .map(PlanBatchDto::getCustomer)
                .collect(Collectors.groupingBy(
                        Function.identity(),
                        Collectors.counting()
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<CounterpartyDto, Long>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        uniqueSortedBuyers.forEach(b -> {
            LoadingInstructionDto loadingInstruction = tankerload.getLoadingInstructions().stream()
                    .filter(li -> li.getCustomer().equals(b))
                    .findFirst()
                    .orElse(null);

            loadingInstructionsRows.add(new LoadingInstructionRow(b, loadingInstruction));
        });

        tankerload.getLoadingInstructions().stream()
                .filter(li -> !uniqueSortedBuyers.contains(li.getCustomer()))
                .forEach(li -> loadingInstructionsRows.add(new LoadingInstructionRow(li.getCustomer(), li)));
    }


    private void saveVolumes() {
        UomDto uomTon = uomService.getByCode(KsssCodeConstants.Uom.TON);

        tankerload.setPlannedGrossLoadingVolume(buildAmount(plannedGrossLoadingVolumeTon, uomTon));
        tankerload.setPlannedNetLoadingVolume(buildAmount(plannedNetLoadingVolumeTon, uomTon));
    }

    private void saveLoadingInstructions() {
        List<LoadingInstructionDto> loadingInstructions = loadingInstructionsRows
                .stream()
                .map(LoadingInstructionRow::getLoadingInstruction)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        loadingInstructions.forEach(p -> p.setTankerload(tankerload));
        tankerload.setLoadingInstructions(loadingInstructions);
    }

    private AmountDto buildAmount(BigDecimal volume, UomDto uom) {
        if (volume == null) {
            return null;
        }

        return AmountDto.builder()
                .value(volume)
                .uom(uom)
                .build();
    }

    public void addLoadingInstructionRow() {
        loadingInstructionsRows.add(new LoadingInstructionRow());
    }

    public void removeLoadingInstructionRow(LoadingInstructionRow row) {
        loadingInstructionsRows.remove(row);
    }

    public void addLoadingInstruction(LoadingInstructionRow row) {
        if (StringUtils.isBlank(tankerload.getLoadingOrderPosition())) {
            String errorMessage = messagesBundle.getString("fieldNotFilledIn");
            Toasts.showError(MessageFormat.format(errorMessage, applicationBundle.getString("loadingOrderPosition")));
            String request = "document.getElementsByClassName('loadingInstructionTabLink')[0].click();";
            Ajax.oncomplete(request);
            return;
        }

        LocalDate creationDate = LocalDate.now();

        LoadingInstructionDto loadingInstructionDto = LoadingInstructionDto.builder()
                .id(UUID.randomUUID())
                .creationDate(creationDate)
                .customer(row.buyer)
                .loadType(LoadType.UP_TO_FULL_CARGO)
                .executor(user.getFullName())
                .tankerload(tankerload)
                .freightConditions(DEFAULT_FREIGHT_CONDITIONS_VALUE)
                .signingConditions(DEFAULT_SIGNING_CONDITIONS_VALUE)
                .counterparty(getCounterparty())
                .addressee(DEFAULT_ADDRESSEE)
                .consignee(getConsignee(row))
                .build();
        loadingInstructionDto.setDocuments(buildLoadingInstructionDocuments());

        row.loadingInstruction = loadingInstructionDto;

        loadingInstructionEditor.prepare(row);
    }

    private List<LoadingInstructionDocumentDto> buildLoadingInstructionDocuments() {
        List<LoadingInstructionDocumentDto> documents = tankerloadService.getAllDocumentTypes()
                .stream()
                .filter(LoadingInstructionDocumentTypeDto::isBinding)
                .map(d -> LoadingInstructionDocumentDto.builder()
                        .id(UUID.randomUUID())
                        .loadingInstructionDocumentType(d)
                        .originalsNumber(d.getDefaultOriginalsNumber())
                        .copiesNumber(d.getDefaultCopiesNumber())
                        .build())
                .collect(Collectors.toCollection(ArrayList::new));

        IntStream.range(0, documents.size())
                .forEach(i -> documents.get(i).setOrdinalNumber((short) (i)));
        return documents;
    }

    public String getInstructionPosition() {
        if (tankerload == null
                || StringUtils.isBlank(tankerload.getLoadingOrderPosition())
                || tankerload.getShippingDateSince() == null
                || tankerload.getShippingDateTill() == null) {
            return null;
        }
        return tankerload.getLoadingOrderPosition() + "|"
                + DateUtils.getDateFormatter().format(tankerload.getShippingDateSince())
                + "-" + DateUtils.getDateFormatter().format(tankerload.getShippingDateTill());
    }

    private String getConsignee(LoadingInstructionRow row) {
        if (row.getBuyer() != null) {
            if (!StringUtils.isBlank(row.getBuyer().getEnglishName())) {
                return DEFAULT_CONSIGNEE_VALUE + row.getBuyer().getEnglishName();
            }
            return DEFAULT_CONSIGNEE_VALUE + row.getBuyer().getName();
        }
        return null;
    }

    private CounterpartyDto getCounterparty() {
        return counterpartyService.getByCode(KsssCodeConstants.Counterparties.LUKOIL_CHERNOMORYE_CODE);
    }

    public List<CargoAcceptanceTypeDto> getCargoAcceptanceTypes() {
        return tankerloadService.getAllCargoAcceptanceTypes();
    }

    public List<NotifyPartyDto> getNotifyParties() {
        return tankerloadService.getAllNotifyParties();
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class TankerloadPlanBatchDto implements Serializable {
        PlanBatchDto planBatch;
        BigDecimal netVolume;

        public String getPlanBatchFormattedValue() {
            if (planBatch == null) {
                return null;
            }
            return planBatch.getId() + ", " + planBatch.getShippingPeriod();
        }

        public String getCargoName() {
            if (planBatch == null) {
                return null;
            }

            if (planBatch.getCargoType() == CargoType.OIL && planBatch.getOilType() != null) {
                return planBatch.getOilType()
                        .getName();
            }

            return planBatch.getMaterial()
                    .getName();
        }
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class LoadingInstructionRow implements Serializable {
        CounterpartyDto buyer;
        LoadingInstructionDto loadingInstruction;

        public String getNumber() {
            return loadingInstruction != null
                    ? loadingInstruction.getNumber()
                    : null;
        }

        public String getDate() {
            return loadingInstruction != null
                    ? loadingInstruction.getCreationDate().toString()
                    : null;
        }

        public String getUnloadingPointName() {
            return loadingInstruction != null
                    ? extractField(loadingInstruction.getUnloadPoint(), UnloadPointDto::getDestination)
                    : null;
        }

        public BigDecimal getVolume() {
            if (loadingInstruction != null) {
                return loadingInstruction.getTankerload().getTankerloadPositions()
                        .stream()
                        .filter(p -> p.getPlanBatch() != null && p.getPlanBatch().getCustomer().equals(buyer))
                        .map(TankerloadPositionDto::getNetVolume)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
            }
            return BigDecimal.ZERO;
        }
    }
}
