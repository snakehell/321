package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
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
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.common.web.userpresentation.LocalUserPresentation;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionExcelExporter;
import com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper;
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
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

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

    final LoadingInstructionExcelExporter loadingInstructionExcelExporter;
    final LoadingInstructionPrintedFormMapper printedFormMapper;
    final TankerloadService tankerloadService;
    final UomService uomService;
    final CounterpartyService counterpartyService;
    final UserService userService;
    final User user;

    @Getter
    TankerloadDto tankerload;

    @Getter
    List<TankerloadPlanBatchDto> tankerloadPlanBatches = new ArrayList<>();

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

    @Getter
    List<LoadingInstructionDocumentTypeDto> allInstructionDocumentTypes = new ArrayList<>();

    @Override
    public void prepare(TankerloadDto tankerload) {
        this.tankerload = tankerload;

        this.allInstructionDocumentTypes = getAllDocumentTypes();
        fillActualLoadingData();
        fillVolumes();
        fillPlanBatchTankerloads();
    }

    @Override
    public void save() {
        saveVolumes();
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

        tankerloadPlanBatches = tankerload.getTankerloadPositions()
                .stream()
                .map(p -> new TankerloadPlanBatchDto(p.getPlanBatch(), p.getNetVolume()))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private void saveVolumes() {
        UomDto uomTon = uomService.getByCode(KsssCodeConstants.Uom.TON);

        tankerload.setPlannedGrossLoadingVolume(buildAmount(plannedGrossLoadingVolumeTon, uomTon));
        tankerload.setPlannedNetLoadingVolume(buildAmount(plannedNetLoadingVolumeTon, uomTon));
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

    public void createLoadingInstruction() {
        LocalDate creationDate = LocalDate.now();

        LoadingInstructionDto loadingInstructionDto = LoadingInstructionDto.builder()
                .id(UUID.randomUUID())
                .creationDate(creationDate)
                .loadType(LoadType.UP_TO_FULL_CARGO)
                .executor(user.getFullName())
                .freightConditions(DEFAULT_FREIGHT_CONDITIONS_VALUE)
                .signingConditions(DEFAULT_SIGNING_CONDITIONS_VALUE)
                .counterparty(getCounterparty())
                .addressee(DEFAULT_ADDRESSEE)
                .consignee(getConsignee())
                .build();
        tankerload.setLoadingInstruction(loadingInstructionDto);
        loadingInstructionDto.setDocuments(buildLoadingInstructionDocuments());

        String request = "document.getElementsByClassName('loadingInstructionTabLink')[0].click();";
        Ajax.oncomplete(request);
    }

    private List<LoadingInstructionDocumentDto> buildLoadingInstructionDocuments() {
        List<LoadingInstructionDocumentDto> loadingInstructionDocuments = new ArrayList<>();
        getBindingDocumentTypes().forEach(d -> {
            loadingInstructionDocuments.add(LoadingInstructionDocumentDto.builder()
                    .id(UUID.randomUUID())
                    .loadingInstructionDocumentType(d)
                    .originalsNumber("1")
                    .copiesNumber("6")
                    .build());
        });
        return loadingInstructionDocuments;
    }

    public String getInstructionPosition() {
        if (StringUtils.isBlank(tankerload.getLoadingOrderPosition())) {
            return null;
        }
        return tankerload.getLoadingOrderPosition() + "|"
                + DateUtils.getDateFormatter().format(tankerload.getShippingDateSince())
                + "-" + DateUtils.getDateFormatter().format(tankerload.getShippingDateTill());
    }

    public void updateConsignee() {
        if (tankerload.getLoadingInstruction() != null) {
            tankerload.getLoadingInstruction().setConsignee(getConsignee());
        }
    }

    private String getConsignee() {
        if (tankerload.getCustomer() != null) {
            if (tankerload.getCustomer().getEnglishName() != null) {
                return DEFAULT_CONSIGNEE_VALUE + tankerload.getCustomer().getEnglishName();
            }
            return DEFAULT_CONSIGNEE_VALUE + tankerload.getCustomer().getName();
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

    public void createEmptyDocument() {
        tankerload.getLoadingInstruction().getDocuments().add(LoadingInstructionDocumentDto.builder()
                .id(UUID.randomUUID())
                .build());
    }

    public void removeDocument(LoadingInstructionDocumentDto loadingInstructionDocument) {
        tankerload.getLoadingInstruction().getDocuments().remove(loadingInstructionDocument);
    }

    public List<LoadingInstructionDocumentTypeDto> getBindingDocumentTypes() {
        return tankerloadService.getAllDocumentTypes(true);
    }

    public List<LoadingInstructionDocumentTypeDto> getAllAvailableDocumentTypes() {
        return allInstructionDocumentTypes.stream()
                .filter(d -> !tankerload.getLoadingInstruction()
                        .getDocuments().stream()
                        .map(LoadingInstructionDocumentDto::getLoadingInstructionDocumentType)
                        .collect(Collectors.toList())
                        .contains(d))
                .collect(Collectors.toList());
    }

    public List<LoadingInstructionDocumentTypeDto> getAllDocumentTypes() {
        return tankerloadService.getAllDocumentTypes(null);
    }

    public void downloadLoadingInstructionExcel() throws IOException {
        loadingInstructionExcelExporter.downloadReport(
                printedFormMapper.mapToPrintedForm(tankerload, buildLocalUserPresentation()));
    }

    private LocalUserPresentation buildLocalUserPresentation() {
        User currentUser = userService.build(user.getId(), true);

        return new LocalUserPresentation(
                currentUser.getFirstName(),
                currentUser.getLastName(),
                currentUser.getMiddleName(),
                currentUser.getEmail(),
                currentUser.getEnclosedInformation().getPhone(),
                currentUser.getEnclosedInformation().getCompanyName(),
                currentUser.getEnclosedInformation().getAdditionalInfo());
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
}
