package com.icicall.lukoil.superproject.web.downloadreports.cargomovement;

import com.icicall.ideal.portal.spring.core.excelexporter.ExcelExporterConfiguration;
import com.icicall.ideal.portal.spring.core.excelexporter.ExcelExporterConfigurationValue;
import com.icicall.ideal.portal.spring.core.excelexporter.converters.ExcludedColumnsConverter;
import com.icicall.ideal.portal.spring.core.persistence.repositories.ExcelExporterRepository;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.CurrentWorkplaceHolder;
import com.icicall.ideal.portal.spring.web.components.excelexporter.ExcelExporterManager;
import com.icicall.lukoil.superproject.application.cargomovement.CargoMovementService;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementColumn;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementExcelExportType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.printedform.CargoMovementPrintedForm;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.cargomovement.CargoMovementManager;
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
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static com.icicall.ideal.portal.spring.core.excelexporter.ExcelExporterConfigurationType.EXCLUDED_COLUMNS;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CargoMovementCustomizableExcelExporterManager extends ExcelExporterManager {

    @Getter
    @Setter
    public boolean allSelected;

    @Getter
    public List<ColumnWrapper> excludedColumns;

    final CargoMovementService cargoMovementService;

    final ResourceBundle messagesBundle;

    final CargoMovementExcelExporter excelExporter;

    ExcelExporterConfigurationValue<List<String>> excludedColumnValue;

    CargoMovementSearchCriteria searchCriteria;

    CargoMovementExcelExportType exportType;

    CargoMovementPrintedForm printedForm;

    public CargoMovementCustomizableExcelExporterManager(ExcelExporterRepository excelExporterRepository,
                                                         CurrentWorkplaceHolder currentWorkplaceHolder,
                                                         User currentUser,
                                                         String keycloakClientId,
                                                         CargoMovementService cargoMovementService,
                                                         ResourceBundle messagesBundle,
                                                         CargoMovementExcelExporter excelExporter) {

        super(excelExporterRepository, currentWorkplaceHolder, currentUser, keycloakClientId);
        this.cargoMovementService = cargoMovementService;
        this.messagesBundle = messagesBundle;
        this.excelExporter = excelExporter;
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
    protected void findAndSetConfigurations() {
        this.configurations = this.excelExporterRepository.findByUsernameAndWorkplaceIdAndClientIdAndExportType(
                this.currentUser.getUsername(),
                this.currentWorkplaceHolder.getWorkplace().getId(),
                this.keycloakClientId,
                exportType.name());
    }

    @Override
    public void saveConfiguration() {
        currentConfiguration.setExportType(exportType.name());
        super.saveConfiguration();
    }

    @Override
    public void prepareReport() {
        if (getExcludedColumnIndexes().size() == exportType.getExcelColumnsCount()) {
            ToastAssistant.showError(messagesBundle.getString("needToChooseAtLeastOneColumn"));
            return;
        }

        printedForm = cargoMovementService.getCustomizablePrintedForm(searchCriteria, exportType);

        if (CollectionUtils.isEmpty(printedForm.getPositions())) {
            String message = messagesBundle.getString("resultsNotFound");
            ToastAssistant.showError(message);
            return;
        }

        if (printedForm.getPositions().size() > 15000) {
            String message = messagesBundle.getString("excelFileContainsTooManyRows");
            ToastAssistant.showInfo(message);
        }

        clickHiddenDownloadButton();
    }

    private void clickHiddenDownloadButton() {
        String query = "document.getElementById('cargoMovementExcelExporterPopup:excelExporterPopupForm:"
                + "hiddenExcelExporterCargoMovementDownloadButton').click()";
        Ajax.oncomplete(query);
    }

    @Override
    public void downloadReport() {
        try {
            if (printedForm != null) {
                excelExporter.downloadReport(printedForm,
                        exportType.getTemplatePath(),
                        exportType.getFileNameBundle(),
                        getExcludedColumnIndexes(),
                        exportType.getExcelColumnsCount() - 1);
            }
            printedForm = null;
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
        List<String> excludedColumnNames = excludedColumns.stream()
                .filter(wrapper -> !wrapper.isSelected())
                .map(wrapper -> wrapper.getColumn().getColumnName())
                .collect(Collectors.toList());

        currentConfiguration.setValue(excludedColumnValue, excludedColumnNames);
    }

    public boolean prepare(CargoMovementManager.Filters filters, CargoMovementExcelExportType exportType) {
        String validateMessage = filters.validateFilters();

        if (!StringUtils.isBlank(validateMessage)) {
            ToastAssistant.showError(messagesBundle.getString(validateMessage));
            return false;
        }

        excludedColumnValue = new ExcelExporterConfigurationValue<>(EXCLUDED_COLUMNS.getName(),
                new ExcludedColumnsConverter());

        this.exportType = exportType;
        allSelected = false;
        searchCriteria = filters.toSearchCriteria();
        excludedColumns = getExcludedColumns(exportType);
        updateConfigurations();
        return true;
    }

    private List<Integer> getExcludedColumnIndexes() {
        return excludedColumns.stream()
                .filter(i -> !i.selected)
                .map(ColumnWrapper::getColumn)
                .map(CargoMovementColumn::getColumnIndex)
                .collect(Collectors.toList());
    }

    private List<ColumnWrapper> getExcludedColumns(CargoMovementExcelExportType exportType) {
        return Arrays.stream(CargoMovementColumn.values())
                .filter(column -> column.getExportType() == exportType)
                .map(column -> new ColumnWrapper(allSelected, column))
                .collect(Collectors.toList());
    }

    private void updateCheckboxes() {
        this.currentConfiguration.getValue(excludedColumnValue)
                .ifPresentOrElse(columns -> {
                    excludedColumns.forEach(
                            wrapper -> wrapper.setSelected(!columns.contains(wrapper.column.getColumnName())));
                    allSelected = columns.isEmpty();
                }, () -> {
                        excludedColumns.forEach(wrapper -> wrapper.setSelected(false));
                        allSelected = false;
                });
    }

    public void onAllColumnsSelected() {
        excludedColumns.forEach(wrapper -> wrapper.setSelected(allSelected));
    }

    public void onItemSelected() {
        allSelected = excludedColumns.stream()
                .allMatch(wrapper -> Boolean.TRUE.equals(wrapper.isSelected()));
    }

    @AllArgsConstructor
    @Data
    public static class ColumnWrapper {
        boolean selected;
        CargoMovementColumn column;
    }
}

