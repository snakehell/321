package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentTypeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.userpresentation.LocalUserPresentation;
import com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionExcelExporter;
import com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedFormMapper;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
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
    final UserService userService;
    final User user;

    @Getter
    TankerloadEditor.LoadingInstructionRow row;
    @Getter
    List<Details> details = new ArrayList<>();
    @Getter
    @Setter
    LoadingInstructionDto loadingInstruction;
    @Getter
    List<LoadingInstructionDocumentTypeDto> allInstructionDocumentTypes = new ArrayList<>();
    @Getter
    boolean opened;

    public void close() {
        opened = false;
    }

    public void prepare(TankerloadEditor.LoadingInstructionRow row) {
        this.row = row;
        this.loadingInstruction = copyStrategy.copy(row.getLoadingInstruction());
        this.allInstructionDocumentTypes = getAllDocumentTypes();
        opened = true;

        fillDetails();

        String request = "document.getElementsByClassName('loadingInstructionTabLink')[0].click();";
        Ajax.oncomplete(request);
    }

    private void fillDetails() {
        details.clear();

        row.getLoadingInstruction().getTankerload()
                .getTankerloadPositions().forEach(tlp -> {
                    PlanBatchDto planBatch = tlp.getPlanBatch();
                    LoadingInstructionDto loadingInstruction = tlp.getLoadingInstruction();
                    if (planBatch != null
                            && loadingInstruction != null
                            && loadingInstruction.equals(row.getLoadingInstruction())) {

                        TransportationOrderDto transportationOrder = planBatch.getTransportationOrder();
                        String telegram = transportationOrder != null
                                ? transportationOrder.getPaymentAssignmentNumber()
                                : null;

                        Details detail = Details.builder()
                                .resources(planBatch.getProducer())
                                .quantity(tlp.getNetVolume())
                                .dogovor(planBatch.getPurchaseContract())
                                .contract(planBatch.getSalesContract())
                                .telegram(telegram)
                                .departurePoint(planBatch.getDeparturePoint())
                                .build();
                        details.add(detail);
                    }
                });
    }

    public void save() {
        TankerloadDto tankerload = loadingInstruction.getTankerload();
        List<LoadingInstructionDto> loadingInstructions = tankerload.getLoadingInstructions();

        loadingInstructions.remove(loadingInstruction);
        loadingInstructions.add(loadingInstruction);

        row.setLoadingInstruction(loadingInstruction);
    }

    public void createEmptyDocument() {
        loadingInstruction.getDocuments().add(LoadingInstructionDocumentDto.builder()
                .id(UUID.randomUUID())
                .originalsNumber("1")
                .copiesNumber("6")
                .build());
    }

    public void removeDocument(LoadingInstructionDocumentDto loadingInstructionDocument) {
        loadingInstruction.getDocuments().remove(loadingInstructionDocument);
    }

    public List<LoadingInstructionDocumentTypeDto> getBindingDocumentTypes() {
        return tankerloadService.getAllDocumentTypes(true);
    }

    public List<LoadingInstructionDocumentTypeDto> getAllAvailableDocumentTypes() {
        return allInstructionDocumentTypes.stream()
                .filter(d -> !loadingInstruction
                        .getDocuments().stream()
                        .map(LoadingInstructionDocumentDto::getLoadingInstructionDocumentType)
                        .collect(Collectors.toList())
                        .contains(d))
                .collect(Collectors.toList());
    }

    private List<LoadingInstructionDocumentTypeDto> getAllDocumentTypes() {
        return tankerloadService.getAllDocumentTypes(null);
    }

    public BigDecimal getTotalQuantity() {
        return details.stream()
                .map(Details::getQuantity)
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


    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Details implements Serializable {
        int rowNumber;
        CounterpartyDto resources;
        BigDecimal quantity;
        ContractDto dogovor;
        ContractDto contract;
        String telegram;
        RouteNodeDto departurePoint;
    }
}
