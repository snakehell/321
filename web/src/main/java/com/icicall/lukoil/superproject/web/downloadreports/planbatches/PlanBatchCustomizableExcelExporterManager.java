package com.icicall.lukoil.superproject.web.downloadreports.planbatches;

import com.icicall.ideal.portal.spring.core.excelexporter.ExcelExporterConfiguration;
import com.icicall.ideal.portal.spring.core.excelexporter.ExcelExporterConfigurationValue;
import com.icicall.ideal.portal.spring.core.excelexporter.converters.ExcludedColumnsConverter;
import com.icicall.ideal.portal.spring.core.persistence.repositories.ExcelExporterRepository;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.CurrentWorkplaceHolder;
import com.icicall.ideal.portal.spring.web.components.excelexporter.ExcelExporterManager;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.common.web.enums.ShippingPeriodType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchPrintedForm;
import com.icicall.lukoil.superproject.web.planbatches.PlanBatchesManager;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.omnifaces.util.Messages;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;

import static com.icicall.ideal.portal.spring.core.excelexporter.ExcelExporterConfigurationType.EXCLUDED_COLUMNS;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlanBatchCustomizableExcelExporterManager extends ExcelExporterManager {

    @Getter
    static final int excelColumnsCount = 58;

    @Getter
    @Setter
    public boolean allSelected;

    @Getter
    public List<ColumnWrapper> excludedColumns;

    final PlanBatchService planBatchService;

    final PlanBatchExcelExporter excelExporter;

    final ResourceBundle messagesBundle;

    final ExcelExporterConfigurationValue<List<String>> excludedColumnValue;

    PlanBatchesManager.Filters filters;

    List<PlanBatchPrintedForm> report = Collections.emptyList();

    public PlanBatchCustomizableExcelExporterManager(ExcelExporterRepository excelExporterRepository,
                                                     CurrentWorkplaceHolder currentWorkplaceHolder,
                                                     User currentUser,
                                                     String keycloakClientId,
                                                     PlanBatchService planBatchService,
                                                     ResourceBundle messagesBundle,
                                                     PlanBatchExcelExporter excelExporter) {

        super(excelExporterRepository, currentWorkplaceHolder, currentUser, keycloakClientId);
        this.planBatchService = planBatchService;
        this.messagesBundle = messagesBundle;
        this.excelExporter = excelExporter;
        this.excludedColumnValue =
                new ExcelExporterConfigurationValue<>(EXCLUDED_COLUMNS.getName(), new ExcludedColumnsConverter());
    }

    @Override
    protected boolean validateBeforeSave() {
        boolean hasDuplicateName = configurations.stream()
                .filter(config -> !config.equals(currentConfiguration))
                .map(ExcelExporterConfiguration::getName)
                .anyMatch(name -> name.equals(currentConfiguration.getName()));

        if (hasDuplicateName) {
            ToastAssistant.showError(messagesBundle.getString("excelExporterConfigurationNameAlreadyExists"));
            Messages.addGlobalError("excelExporterConfigurationNameAlreadyExists");
            return false;
        }

        return true;
    }

    @Override
    public void prepareReport() {
        if (getExcludedColumnIndexes().size() == excelColumnsCount) {
            ToastAssistant.showError(messagesBundle.getString("needToChooseAtLeastOneColumn"));
            return;
        }

        report = planBatchService.getPlanBatchCustomizablePrintedFormReport(filters.toSearchCriteria());

        if (CollectionUtils.isEmpty(report)) {
            ToastAssistant.showError(messagesBundle.getString("resultsNotFound"));
            return;
        }

        clickHiddenDownloadButton();
    }

    private void clickHiddenDownloadButton() {
        String query = "document.getElementById('planBatchExcelExporterPopup:excelExporterPopupForm:"
                + "hiddenExcelExporterPlanBatchesDownloadButton').click()";
        Ajax.oncomplete(query);
    }

    @Override
    public void downloadReport() {
        try {
            if (!CollectionUtils.isEmpty(report)) {
                List<YearMonth> shippingDates;

                if (filters.getShippingPeriodType() == ShippingPeriodType.MONTH) {
                    shippingDates = List.of(filters.getShippingPeriod());
                } else {
                    shippingDates = List.of(filters.getShippingMonthSince(), filters.getShippingMonthTill());
                }
                excelExporter.downloadCustomizableReport(report, shippingDates, getExcludedColumnIndexes());
            }
            report = Collections.emptyList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void onCurrentConfigurationChange() {
        updateCheckboxes();
    }

    @Override
    protected void saveConfigurationValues() {
        List<String> columnNames = new ArrayList<>();
        excludedColumns.forEach(wrapper -> {
            if (!wrapper.flag) {
                columnNames.add(wrapper.column.getColumnName());
            }
        });
        currentConfiguration.setValue(excludedColumnValue, columnNames);
    }

    public boolean prepare(PlanBatchesManager.Filters filters) {
        allSelected = false;
        this.filters = filters;
        excludedColumns = fillExcludedColumns();
        updateConfigurations();
        return true;
    }

    private List<Integer> getExcludedColumnIndexes() {
        List<Integer> indexes = new ArrayList<>();
        excludedColumns.stream()
                .filter(i -> !i.flag)
                .map(ColumnWrapper::getColumn)
                .map(PlanBatchColumn::getColumnIndex)
                .forEach(indexes::add);
        return indexes;
    }

    private List<ColumnWrapper> fillExcludedColumns() {
        List<ColumnWrapper> columnsList = new ArrayList<>();
        int length = getExcelExporterColumns().length;
        for (int i = 0; i < length; i++) {
            columnsList.add(new ColumnWrapper(allSelected, getExcelExporterColumns()[i]));
        }
        return columnsList;
    }

    private void updateCheckboxes() {
        List<String> columnNames = this.currentConfiguration.getValue(excludedColumnValue)
                .orElse(null);

        if (columnNames != null) {
            excludedColumns.forEach(wrapper -> {
                if (!columnNames.contains(wrapper.column.getColumnName())) {
                    wrapper.setFlag(Boolean.TRUE);
                } else {
                    wrapper.setFlag(Boolean.FALSE);
                }
            });

            allSelected = columnNames.size() == 0;
        } else {
            excludedColumns.forEach(wrapper -> wrapper.setFlag(Boolean.FALSE));
            allSelected = false;
        }
    }

    public void onAllColumnsSelected() {
        excludedColumns.forEach(wrapper -> wrapper.setFlag(allSelected));
    }

    public void onItemSelected() {
        allSelected = excludedColumns.stream()
                .allMatch(wrapper -> Boolean.TRUE.equals(wrapper.getFlag()));
    }

    private PlanBatchColumn[] getExcelExporterColumns() {
        return PlanBatchColumn.values();
    }

    @AllArgsConstructor
    @Data
    public static class ColumnWrapper {
        Boolean flag;
        PlanBatchColumn column;
    }
}
