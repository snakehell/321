package com.icicall.lukoil.superproject.web.config;

import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.faces.view.ViewScoped;
import java.util.ResourceBundle;

@Configuration
public class ApplicationResourceBundleConfig {
    @Bean
    @ViewScoped
    public ResourceBundle applicationBundle(LocaleController localeController) {
        final String applicationName = "com.icicall.lukoil.superproject.web.Application";
        return ResourceBundle.getBundle(applicationName, localeController.getLocale());
    }

    @Bean
    @ViewScoped
    public ResourceBundle enumsBundle(LocaleController localeController) {
        final String applicationName = "com.icicall.lukoil.superproject.web.Enums";
        return ResourceBundle.getBundle(applicationName, localeController.getLocale());
    }

    @Bean
    @ViewScoped
    public ResourceBundle messagesBundle(LocaleController localeController) {
        final String messagesName = "com.icicall.lukoil.superproject.web.Messages";
        return ResourceBundle.getBundle(messagesName, localeController.getLocale());
    }

    @Bean
    @ViewScoped
    public ResourceBundle filesLoadingBundle(LocaleController localeController) {
        return ResourceBundle.getBundle("com.icicall.lukoil.superproject.web.FilesLoading",
                localeController.getLocale());
    }

    @Bean
    @ViewScoped
    public ResourceBundle tariffsBundle(LocaleController localeController) {
        final String tariffsName = "com.icicall.lukoil.superproject.web.Tariffs";
        return ResourceBundle.getBundle(tariffsName, localeController.getLocale());
    }

    @Bean
    @ViewScoped
    public ResourceBundle printedFormBundle(LocaleController localeController) {
        final String bundleName = "com.icicall.lukoil.superproject.web.PrintedForm";
        return ResourceBundle.getBundle(bundleName, localeController.getLocale());
    }

    @Bean
    @ViewScoped
    public ResourceBundle transportationOrderPlacementBundle() {
        final String transportationOrderName = "com.icicall.lukoil.superproject.web.TransportationOrderPlacement";
        return ResourceBundle.getBundle(transportationOrderName);
    }

    @Bean
    @ViewScoped
    public ResourceBundle loadingInstructionsBundle() {
        return ResourceBundle.getBundle("com.icicall.lukoil.superproject.web.LoadingInstructions");
    }

    @Bean
    @ViewScoped
    public ResourceBundle entitiesBundle(LocaleController localeController) {
        final String entitiesBundleName = "com.icicall.lukoil.superproject.web.Entities";
        return ResourceBundle.getBundle(entitiesBundleName, localeController.getLocale());
    }

    @Bean
    @ViewScoped
    public ResourceBundle downloadReportBundle() {
        return ResourceBundle.getBundle("com.icicall.lukoil.superproject.web.DownloadReport");
    }

    @Bean
    @ViewScoped
    public ResourceBundle portShipmentsBundle(LocaleController localeController) {
        final String portShipmentsBundleName = "com.icicall.lukoil.superproject.web.PortShipments";
        return ResourceBundle.getBundle(portShipmentsBundleName, localeController.getLocale());
    }

    @Bean
    @ViewScoped
    public ResourceBundle validationBundle(LocaleController localeController) {
        final String validationBundleName = "com.icicall.lukoil.superproject.web.Validation";
        return ResourceBundle.getBundle(validationBundleName, localeController.getLocale());
    }

    @Bean
    @ViewScoped
    public ResourceBundle excelExporterConfigurationBundle(LocaleController localeController) {
        final String excelExporterConfigurationName = "com.icicall.lukoil.superproject.web.ExcelExporterConfiguration";
        return ResourceBundle.getBundle(excelExporterConfigurationName, localeController.getLocale());
    }

    @Bean
    @ViewScoped
    public ResourceBundle forecastsProcessingBundle(LocaleController localeController) {
        final String forecastsProcessingBundleName = "com.icicall.lukoil.superproject.web.ForecastsProcessing";
        return ResourceBundle.getBundle(forecastsProcessingBundleName, localeController.getLocale());
    }

    @Bean
    @ViewScoped
    public ResourceBundle tankerloadsBundle(LocaleController localeController) {
        final String tankerloadsBundleName = "com.icicall.lukoil.superproject.web.Tankerloads";
        return ResourceBundle.getBundle(tankerloadsBundleName, localeController.getLocale());
    }

    @Bean
    @ViewScoped
    public ResourceBundle cargoMovementBundle(LocaleController localeController) {
        final String cargoMovementBundleName = "com.icicall.lukoil.superproject.web.CargoMovement";
        return ResourceBundle.getBundle(cargoMovementBundleName, localeController.getLocale());
    }

    @Bean
    @ViewScoped
    public ResourceBundle plannedOrdersBundle(LocaleController localeController) {
        final String plannedOrdersBundleName = "com.icicall.lukoil.superproject.web.PlannedOrders";
        return ResourceBundle.getBundle(plannedOrdersBundleName, localeController.getLocale());
    }
}
