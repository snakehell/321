package com.icicall.lukoil.superproject.application.downloadreports;

import com.icicall.lukoil.superproject.application.downloadreports.barrelparameters.BarrelParametersPrintedFormQuery;
import com.icicall.lukoil.superproject.application.downloadreports.briefregistershipmentdata.BriefRegisterShipmentDataPrintedFormQuery;
import com.icicall.lukoil.superproject.application.downloadreports.contractenforcement.ContractEnforcementPrintedFormQuery;
import com.icicall.lukoil.superproject.application.downloadreports.exportsummary.ExportSummaryPrintedFormQuery;
import com.icicall.lukoil.superproject.application.downloadreports.fullregistershipmentsdata.FullRegisterShipmentsDataPrintedFormQuery;
import com.icicall.lukoil.superproject.application.downloadreports.linkedplanbatches.LinkedPlanBatchesPrintedFormQuery;
import com.icicall.lukoil.superproject.application.downloadreports.masstransferact.MassTransferActPrintedFormQuery;
import com.icicall.lukoil.superproject.application.downloadreports.oilquality.OilQualityPrintedFormQuery;
import com.icicall.lukoil.superproject.application.downloadreports.operationsummary.OperationSummaryPrintedFormQuery;
import com.icicall.lukoil.superproject.application.downloadreports.pipeoilsupplies.PipeOilSuppliesPrintedFormQuery;
import com.icicall.lukoil.superproject.application.downloadreports.portshipments.PortShipmentsPrintedFormQuery;
import com.icicall.lukoil.superproject.application.downloadreports.productmovements.ProductMovementsPrintedFormBuilder;
import com.icicall.lukoil.superproject.application.downloadreports.refineryshipmentsbalance.RefineryShipmentsBalancePrintedFormQuery;
import com.icicall.lukoil.superproject.application.downloadreports.tankershipments.TankerShipmentsPrintedFormBuilder;
import com.icicall.lukoil.superproject.common.web.downloadreports.barrelparameters.BarrelParametersPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.barrelparameters.BarrelParametersSearchCriteria;
import com.icicall.lukoil.superproject.common.web.downloadreports.briefregistershipmentdata.BriefRegisterShipmentDataPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.briefregistershipmentdata.BriefRegisterShipmentDataSearchCriteria;
import com.icicall.lukoil.superproject.common.web.downloadreports.contractenforcement.ContractEnforcementPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.contractenforcement.ContractEnforcementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.downloadreports.exportsummary.ExportSummaryPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.exportsummary.ExportSummarySearchCriteria;
import com.icicall.lukoil.superproject.common.web.downloadreports.fullregistershipmentsdata.FullRegisterShipmentsDataSearchCriteria;
import com.icicall.lukoil.superproject.common.web.downloadreports.fullregistershipmentsdata.FullRegisterShipmentsPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.linkedplanbatches.LinkedPlanBatchesPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.linkedplanbatches.LinkedPlanBatchesSearchCriteria;
import com.icicall.lukoil.superproject.common.web.downloadreports.masstransferact.MassTransferActPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.masstransferact.MassTransferActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.downloadreports.oilquality.OilQualityPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.oilquality.OilQualitySearchCriteria;
import com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary.OperationSummaryPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary.OperationSummarySearchCriteria;
import com.icicall.lukoil.superproject.common.web.downloadreports.pipeoilsupplies.PipeOilSuppliesPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.pipeoilsupplies.PipeOilSuppliesSearchCriteria;
import com.icicall.lukoil.superproject.common.web.downloadreports.portshipments.PortShipmentsPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.portshipments.PortShipmentsSearchCriteria;
import com.icicall.lukoil.superproject.common.web.downloadreports.productmovements.ProductMovementsPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.productmovements.ProductMovementsSearchCriteria;
import com.icicall.lukoil.superproject.common.web.downloadreports.refineryshipmentsbalance.RefineryShipmentsBalancePrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.refineryshipmentsbalance.RefineryShipmentsBalanceSearchCriteria;
import com.icicall.lukoil.superproject.common.web.downloadreports.tankershipments.TankerShipmentsPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.tankershipments.TankerShipmentsSearchCriteria;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.ResourceBundle;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DownloadReportService {

    BarrelParametersPrintedFormQuery barrelParametersPrintedFormQuery;
    PortShipmentsPrintedFormQuery portShipmentsPrintedFormQuery;
    MassTransferActPrintedFormQuery massTransferActPrintedFormQuery;
    OilQualityPrintedFormQuery oilQualityPrintedFormQuery;
    RefineryShipmentsBalancePrintedFormQuery refineryShipmentsBalancePrintedFormQuery;
    TankerShipmentsPrintedFormBuilder tankerShipmentsPrintedFormBuilder;
    ProductMovementsPrintedFormBuilder productMovementsPrintedFormBuilder;
    ExportSummaryPrintedFormQuery exportSummaryPrintedFormQuery;
    BriefRegisterShipmentDataPrintedFormQuery briefRegisterShipmentDataPrintedFormQuery;
    FullRegisterShipmentsDataPrintedFormQuery fullRegisterShipmentsDataPrintedFormQuery;
    PipeOilSuppliesPrintedFormQuery pipeOilSuppliesPrintedFormQuery;
    LinkedPlanBatchesPrintedFormQuery linkedPlanBatchesPrintedFormQuery;
    OperationSummaryPrintedFormQuery operationSummaryPrintedFormQuery;
    ContractEnforcementPrintedFormQuery contractEnforcementPrintedFormQuery;

    public List<PortShipmentsPrintedForm> getPortShipmentsReport(@NotNull PortShipmentsSearchCriteria searchCriteria) {
        return portShipmentsPrintedFormQuery.perform(searchCriteria);
    }

    public MassTransferActPrintedForm getMassTransferActReport(@NotNull MassTransferActSearchCriteria searchCriteria) {
        return massTransferActPrintedFormQuery.perform(searchCriteria);
    }

    public OilQualityPrintedForm getOilQualityReport(@NotNull OilQualitySearchCriteria searchCriteria) {
        return oilQualityPrintedFormQuery.perform(searchCriteria);
    }

    public BarrelParametersPrintedForm getBarrelParametersReport(
            @NotNull BarrelParametersSearchCriteria searchCriteria) {
        return barrelParametersPrintedFormQuery.perform(searchCriteria);
    }

    public TankerShipmentsPrintedForm getTankerShipmentsReport(@NotNull TankerShipmentsSearchCriteria searchCriteria) {
        return tankerShipmentsPrintedFormBuilder.build(searchCriteria);
    }

    public ProductMovementsPrintedForm getProductMovementsReport(
            @NonNull ProductMovementsSearchCriteria searchCriteria) {
        return productMovementsPrintedFormBuilder.build(searchCriteria);
    }

    public RefineryShipmentsBalancePrintedForm getRefineryShipmentsBalanceReport(
            @NotNull RefineryShipmentsBalanceSearchCriteria searchCriteria,
            @NotNull ResourceBundle downloadReportBundle) {
        return refineryShipmentsBalancePrintedFormQuery.perform(searchCriteria, downloadReportBundle);
    }

    public List<ExportSummaryPrintedForm.ExportDeal> getExportSummaryReport(
            @NotNull ExportSummarySearchCriteria searchCriteria) {
        return exportSummaryPrintedFormQuery.perform(searchCriteria);
    }

    public BriefRegisterShipmentDataPrintedForm getBriefRegisterShipmentDataReport(
            @NotNull BriefRegisterShipmentDataSearchCriteria searchCriteria) {
        return briefRegisterShipmentDataPrintedFormQuery.perform(searchCriteria);
    }

    public FullRegisterShipmentsPrintedForm getFullRegisterShipmentsDataReport(
            @NonNull FullRegisterShipmentsDataSearchCriteria searchCriteria,
            @NonNull ResourceBundle downloadReportBundle) {
        return fullRegisterShipmentsDataPrintedFormQuery.perform(searchCriteria, downloadReportBundle);
    }

    public PipeOilSuppliesPrintedForm getPipeOilSuppliesReport(
            @NotNull PipeOilSuppliesSearchCriteria searchCriteria) {
        return pipeOilSuppliesPrintedFormQuery.perform(searchCriteria);
    }

    public LinkedPlanBatchesPrintedForm getLinkedPlanBatchesReport(
            @NotNull LinkedPlanBatchesSearchCriteria searchCriteria) {
        return linkedPlanBatchesPrintedFormQuery.perform(searchCriteria);
    }

    public OperationSummaryPrintedForm getOperationSummaryReport(
            @NonNull OperationSummarySearchCriteria searchCriteria) {
        return operationSummaryPrintedFormQuery.perform(searchCriteria);
    }

    public ContractEnforcementPrintedForm getContractEnforcementReport(
            @NonNull ContractEnforcementSearchCriteria searchCriteria) {
        return contractEnforcementPrintedFormQuery.perform(searchCriteria);
    }
}
