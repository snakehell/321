package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.unloadpoints.UnloadPointService;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentTypeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointDto;
import com.icicall.lukoil.superproject.common.web.userpresentation.LocalUserPresentation;
import com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionExcelExporter;
import com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper;
import com.icicall.lukoil.superproject.web.utils.FormatUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoadingInstructionEditor {
    final LoadingInstructionCopyStrategy copyStrategy;
    final TankerloadService tankerloadService;
    final LoadingInstructionExcelExporter loadingInstructionExcelExporter;
    final LoadingInstructionPrintedFormMapper printedFormMapper;
    final UnloadPointService unloadPointService;
    final UserService userService;
    final User user;
    final ResourceBundle loadingInstructionsBundle;
    final ResourceBundle messagesBundle;

    @Getter
    TankerloadEditor.LoadingInstructionRow row;

    @Getter
    List<TankerloadPositionDto> details = new ArrayList<>();

    @Getter
    List<String> unloadPointRadioElements = new ArrayList<>();

    @Getter
    @Setter
    LoadingInstructionDto loadingInstruction;
    OilTypeDto oilTypeFromInitialPlanBatch;
    @Getter
    List<LoadingInstructionDocumentTypeDto> allInstructionDocumentTypes = new ArrayList<>();
    @Getter
    List<PlanBatchDto> allAvailablePlantBatches = new ArrayList<>();
    List<TankerloadPositionDto> alreadyExistingPositions = new ArrayList<>();
    @Getter
    boolean opened;

    @Getter
    @Setter
    String unloadPointManual;

    @Getter
    @Setter
    UnloadPointDto unloadPoint;

    @Getter
    @Setter
    String unloadPointRadioElement;

    public void close() {
        opened = false;
    }

    public void prepare(TankerloadEditor.LoadingInstructionRow row) {
        this.row = row;
        this.loadingInstruction = copyStrategy.copy(row.getLoadingInstruction());
        this.allInstructionDocumentTypes = getAllDocumentTypes();
        this.allAvailablePlantBatches = getAllPlanBatches();
        opened = true;

        sortDocuments();
        fillDetails();
        fillOilType();
        fillUnloadPoint();
        fillUnloadPointRadioElements();

        String request = "document.getElementsByClassName('loadingInstructionTabLink')[0].click();";
        Ajax.oncomplete(request);
    }

    private void sortDocuments() {
        loadingInstruction.getDocuments()
                .sort(Comparator.comparing(LoadingInstructionDocumentDto::getOrdinalNumber));
    }

    private void fillDetails() {
        details.clear();
        alreadyExistingPositions.clear();

        details.addAll(
                row.getLoadingInstruction().getTankerload().getTankerloadPositions()
                .stream()
                .filter(p -> p.getPlanBatch() != null
                        && p.getPlanBatch().getCustomer().equals(row.getBuyer()))
                .sorted(Comparator.comparing(TankerloadPositionDto::getBillOfLadingPlanNumber,
                        Comparator.nullsLast(Integer::compareTo)))
                .collect(Collectors.toList()));

        alreadyExistingPositions.addAll(details);
    }

    private void fillOilType() {
        if (isOilCargoType()) {
            oilTypeFromInitialPlanBatch = details.stream()
                    .map(TankerloadPositionDto::getPlanBatch)
                    .map(PlanBatchDto::getOilType)
                    .findFirst()
                    .orElse(null);

            if (oilTypeFromInitialPlanBatch != null) {
                loadingInstruction.setOilType(oilTypeFromInitialPlanBatch);
            }
        }
    }

    public boolean isOilCargoType() {
        return this.loadingInstruction.getTankerload().getCargoType() == CargoType.OIL;
    }

    public boolean isOilTypePreFilled() {
        return oilTypeFromInitialPlanBatch != null;
    }

    public void save() {
        if (isDestinationDuplicate()) {
            Toasts.showError("enteredDestinationAlreadyExists");
            return;
        }

        saveUnloadPoint();

        details.forEach(d -> {
            d.setLoadingInstruction(loadingInstruction);
        });

        TankerloadDto tankerload = loadingInstruction.getTankerload();
        List<LoadingInstructionDto> loadingInstructions = tankerload.getLoadingInstructions();

        saveTankerloadPositions();

        loadingInstructions.remove(loadingInstruction);
        loadingInstructions.add(loadingInstruction);

        row.setLoadingInstruction(loadingInstruction);
    }

    private boolean isDestinationDuplicate() {
        if (!isUnloadPointFromDictionary() && StringUtils.hasText(unloadPointManual)) {
            return unloadPointService.isExists(unloadPointManual);
        }

        return false;
    }

    private void saveTankerloadPositions() {
        this.loadingInstruction.getTankerload().getTankerloadPositions().removeIf(details::contains);
        this.loadingInstruction.getTankerload().getTankerloadPositions().addAll(details);
    }

    public String getRowStyleClass(TankerloadPositionDto position) {
        return position.getLoadingInstruction() == null
                ? "unlinked-row"
                : "";
    }

    public void createEmptyDocument() {
        getAllAvailableDocumentTypes()
                .stream()
                .findFirst()
                .ifPresent(document -> loadingInstruction.getDocuments().add(
                        LoadingInstructionDocumentDto.builder()
                                .id(UUID.randomUUID())
                                .originalsNumber(document.getDefaultOriginalsNumber())
                                .copiesNumber(document.getDefaultCopiesNumber())
                                .ordinalNumber((short) loadingInstruction.getDocuments().size())
                                .build()));
    }

    public void removeDocument(LoadingInstructionDocumentDto loadingInstructionDocument) {
        loadingInstruction.getDocuments().remove(loadingInstructionDocument);
    }

    public List<LoadingInstructionDocumentTypeDto> getAllAvailableDocumentTypes() {
        List<LoadingInstructionDocumentTypeDto> existingTypes = loadingInstruction.getDocuments()
                .stream()
                .map(LoadingInstructionDocumentDto::getLoadingInstructionDocumentType)
                .collect(Collectors.toList());

        List<LoadingInstructionDocumentTypeDto> result = new ArrayList<>(allInstructionDocumentTypes);
        result.removeAll(existingTypes);
        return result;
    }

    private List<LoadingInstructionDocumentTypeDto> getAllDocumentTypes() {
        return tankerloadService.getAllDocumentTypes();
    }

    private List<PlanBatchDto> getAllPlanBatches() {
        return tankerloadService.getAllAvailableForAddingPlanBatches(loadingInstruction);
    }

    public BigDecimal getTotalQuantity() {
        return details.stream()
                .map(TankerloadPositionDto::getNetVolume)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void downloadLoadingInstructionExcel() throws IOException {
        loadingInstructionExcelExporter.downloadReport(
                printedFormMapper.mapToPrintedForm(loadingInstruction, buildLocalUserPresentation()));
    }

    private LocalUserPresentation buildLocalUserPresentation() {
        User currentUser = userService.build(user.getId(), true);

        return LocalUserPresentation.builder()
                .firstName(currentUser.getFirstName())
                .lastName(currentUser.getLastName())
                .middleName(currentUser.getMiddleName())
                .email(currentUser.getEmail())
                .phoneNumber(currentUser.getEnclosedInformation().getPhone())
                .companyName(currentUser.getEnclosedInformation().getCompanyName())
                .additionalInfo(currentUser.getEnclosedInformation().getAdditionalInfo())
                .build();
    }

    public void createEmptyDetail() {
        details.add(TankerloadPositionDto.builder()
                .billOfLadingPlanNumber(getNextDetailNumber())
                .loadingInstruction(loadingInstruction)
                .tankerload(loadingInstruction.getTankerload())
                .build());
    }

    public void removeDetail(TankerloadPositionDto detail) {
        details.remove(detail);
    }

    private Integer getNextDetailNumber() {
        return details.stream()
                .map(TankerloadPositionDto::getBillOfLadingPlanNumber)
                .filter(Objects::nonNull)
                .max(Integer::compareTo)
                .map(n -> n + 1)
                .orElse(1);
    }

    public String getPlanBatchFormattedValue(PlanBatchDto planBatch) {
        if (planBatch.getTransportationOrder() != null
                && StringUtils.hasText(planBatch.getTransportationOrder().getRouteTelegramNumber())) {
            TransportationOrderDto transportationOrder = planBatch.getTransportationOrder();
            return MessageFormat.format(loadingInstructionsBundle.getString("planBatchLabel"),
                    transportationOrder.getRouteTelegramNumber(),
                    DateUtils.getDateFormatter().format(transportationOrder.getRouteTelegramDate()),
                    FormatUtils.formatDecimalValue("#,##0.####", transportationOrder.getQuantityIn()));
        } else {
            return planBatch.getId().toString();
        }
    }

    public boolean isExistingPosition(TankerloadPositionDto tankerloadPosition) {
        return alreadyExistingPositions.contains(tankerloadPosition);
    }

    public void onPlanBatchChange(TankerloadPositionDto detail) {
        detail.setNetVolume(detail.getPlanBatch().getAmount().getValue());
    }

    private void fillUnloadPoint() {
        this.unloadPointManual = null;
        this.unloadPoint = row.getLoadingInstruction().getUnloadPoint();
    }

    private void saveUnloadPoint() {
        if (!isUnloadPointFromDictionary() && StringUtils.hasText(unloadPointManual)) {
            this.unloadPoint = UnloadPointDto.builder()
                    .id(UUID.randomUUID())
                    .destination(unloadPointManual)
                    .build();
        }

        loadingInstruction.setUnloadPoint(unloadPoint);
    }

    public void onUnloadPointManuallyChange() {
        if (isDestinationDuplicate()) {
            Toasts.showError(messagesBundle.getString("enteredDestinationAlreadyExists"));
            unloadPointManual = null;
        }
    }

    public void onUnloadPointRadioButtonClick() {
        if (!isUnloadPointFromDictionary()) {
            unloadPoint = null;
        }
    }

    private void fillUnloadPointRadioElements() {
        this.unloadPointRadioElement = DestinationRadioValues.FROM_DICTIONARY;
        this.unloadPointRadioElements = List.of(DestinationRadioValues.FROM_DICTIONARY, DestinationRadioValues.MANUAL);
    }

    public boolean isUnloadPointFromDictionary() {
        return unloadPointRadioElement.equals(DestinationRadioValues.FROM_DICTIONARY);
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    private static class DestinationRadioValues {
        private static final String FROM_DICTIONARY = "fromDictionary";
        private static final String MANUAL = "manually";
    }
}
