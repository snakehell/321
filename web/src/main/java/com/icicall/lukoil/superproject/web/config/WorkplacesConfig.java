package com.icicall.lukoil.superproject.web.config;

import com.icicall.ideal.portal.spring.core.workplaces.Workplace;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Конфигурация, в которой указан список рабочих мест.
 */
@Configuration
public class WorkplacesConfig {

    /**
     * "Движение грузов".
     */
    @Bean
    public Workplace cargoMovementWorkplace() {
        return Workplace.builder()
                .id("main.cargoMovement")
                .path("/main/cargoMovement.xhtml")
                .build();
    }

    /**
     * "Работа с партиями".
     */
    @Bean
    public Workplace planBatchesWorkplace() {
        return Workplace.builder()
                .id("main.planBatches")
                .path("/main/planBatches.xhtml")
                .build();
    }

    /**
     * Танкерные номинации.
     */
    @Bean
    public Workplace tankerloadsWorkplace() {
        return Workplace.builder()
                .id("main.tankerloads")
                .path("/main/tankerloads.xhtml")
                .build();
    }

    /**
     * Речные номинации.
     */
    @Bean
    public Workplace riverloadsWorkplace() {
        return Workplace.builder()
                .id("main.riverloads")
                .path("/main/riverloads.xhtml")
                .build();
    }

    /**
     * "Цепочки поставок".
     */
    @Bean
    public Workplace supplyChainsWorkplace() {
        return Workplace.builder()
                .id("main.supplyChains")
                .path("/main/supplyChains.xhtml")
                .build();
    }

    /**
     * "Отгрузки в портах".
     */
    @Bean
    public Workplace portShipmentsWorkplace() {
        return Workplace.builder()
                .id("main.portShipments")
                .path("/main/portShipments.xhtml")
                .build();
    }

    /**
     * Соответствие кодировок справочников.
     */
    @Bean
    public Workplace externalEncodingDictionariesWorkplace() {
        return Workplace.builder()
                .id("main.externalEncodingDictionaries")
                .path("/main/externalEncodingDictionaries.xhtml")
                .build();
    }

    /**
     * Акты инвентаризации.
     */
    @Bean
    public Workplace inventoriesWorkplace() {
        return Workplace.builder()
                .id("main.inventories")
                .path("/main/inventories.xhtml")
                .build();
    }

    /**
     * Загрузчик файлов.
     */
    @Bean
    public Workplace documentsUploaderWorkplace() {
        return Workplace.builder()
                .id("main.filesLoading")
                .path("/filesloading/filesLoading.xhtml")
                .build();
    }

    /**
     * Загрузка актов перевалки.
     */
    @Bean
    public Workplace transshipmentActsDataProcessingWorkplace() {
        return Workplace.builder()
                .id("main.transshipmentActsDataProcessing")
                .path("/filesloading/transshipmentActsDataProcessing.xhtml")
                .build();
    }

    /**
     * Справочник "Грузопотоки".
     */
    @Bean
    public Workplace cargoFlowsWorkplace() {
        return Workplace.builder()
                .id("dictionaries.cargoFlows")
                .path("/dictionaries/cargoFlows.xhtml")
                .build();
    }

    /**
     * Справочник "Контракты".
     */
    @Bean
    public Workplace contractsWorkplace() {
        return Workplace.builder()
                .id("dictionaries.contracts")
                .path("/dictionaries/contracts.xhtml")
                .build();
    }

    /**
     * Справочник "Разрешения инспекторов".
     */
    @Bean
    public Workplace inspectorPermissionsWorkplace() {
        return Workplace.builder()
                .id("dictionaries.inspectorPermissions")
                .path("/dictionaries/inspectorPermissions.xhtml")
                .build();
    }

    /**
     * Справочник "Условия фрахта".
     */
    @Bean
    public Workplace freightConditionsWorkplace() {
        return Workplace.builder()
                .id("dictionaries.freightConditions")
                .path("/dictionaries/freightConditions.xhtml")
                .build();
    }

    /**
     * Справочник "Таможенные декларации".
     */
    @Bean
    public Workplace customCargoDeclarationsWorkplace() {
        return Workplace.builder()
                .id("dictionaries.customCargoDeclarations")
                .path("/dictionaries/customCargoDeclarations.xhtml")
                .build();
    }

    /**
     * Справочник "ТМЦ и услуги".
     */
    @Bean
    public Workplace materialTechnicalResourcesWorkplace() {
        return Workplace.builder()
                .id("dictionaries.materialTechnicalResources")
                .path("/dictionaries/materialTechnicalResources.xhtml")
                .build();
    }

    /**
     * Справочник "Маршруты".
     */
    @Bean
    public Workplace routesWorkplace() {
        return Workplace.builder()
                .id("dictionaries.routes")
                .path("/dictionaries/routes.xhtml")
                .build();
    }

    /**
     * Справочник "Танкеры".
     */
    @Bean
    public Workplace tankersWorkplace() {
        return Workplace.builder()
                .id("dictionaries.tankers")
                .path("/dictionaries/tankers.xhtml")
                .build();
    }

    /**
     * Справочник КССС "Контрагенты".
     */
    @Bean
    public Workplace counterpartiesWorkplace() {
        return Workplace.builder()
                .id("dictionaries.counterparties")
                .path("/dictionaries/counterparties.xhtml")
                .build();
    }

    /**
     * Справочник КССС "Транспортные узлы".
     */
    @Bean
    public Workplace routeNodesWorkplace() {
        return Workplace.builder()
                .id("dictionaries.routeNodes")
                .path("/dictionaries/routeNodes.xhtml")
                .build();
    }

    /**
     * Справочник КССС "Условия поставок".
     */
    @Bean
    public Workplace supplyConditionsWorkplace() {
        return Workplace.builder()
                .id("dictionaries.supplyConditions")
                .path("/dictionaries/supplyConditions.xhtml")
                .build();
    }

    /**
     * Справочник КССС "Направления поставок".
     */
    @Bean
    public Workplace supplyDirectionsWorkplace() {
        return Workplace.builder()
                .id("dictionaries.supplyDirections")
                .path("/dictionaries/supplyDirections.xhtml")
                .build();
    }

    /**
     * Справочник "Тарифы".
     */
    @Bean
    public Workplace tariffsWorkplace() {
        return Workplace.builder()
                .id("dictionaries.tariffs")
                .path("/dictionaries/tariffs.xhtml")
                .build();
    }

    /**
     * Справочник "Пункты перевалки".
     */
    @Bean
    public Workplace transportHubsWorkplace() {
        return Workplace.builder()
                .id("dictionaries.transportHubs")
                .path("/dictionaries/transportHubs.xhtml")
                .build();
    }

    /**
     * Справочник "Районы сбыта".
     */
    @Bean
    public Workplace salesPlacesWorkplace() {
        return Workplace.builder()
                .id("dictionaries.salesPlaces")
                .path("/dictionaries/salesPlaces.xhtml")
                .build();
    }

    /**
     * Справочник "Условия подписания".
     */
    @Bean
    public Workplace signingConditionsWorkplace() {
        return Workplace.builder()
                .id("dictionaries.signingConditions")
                .path("/dictionaries/signingConditions.xhtml")
                .build();
    }

    /**
     * Справочник "Ответственные лица".
     */
    @Bean
    public Workplace responsiblePersonsWorkplace() {
        return Workplace.builder()
                .id("dictionaries.responsiblePersons")
                .path("/dictionaries/responsiblePersons.xhtml")
                .build();
    }

    /**
     * Справочник "Документы инструкций".
     */
    @Bean
    public Workplace loadingInstructionDocumentTypesWorkplace() {
        return Workplace.builder()
                .id("dictionaries.loadingInstructionDocumentTypes")
                .path("/dictionaries/loadingInstructionDocumentTypes.xhtml")
                .build();
    }

    /**
     * Справочник "Требования покупателя".
     */
    @Bean
    public Workplace buyerRequirementsWorkplace() {
        return Workplace.builder()
                .id("dictionaries.buyerRequirements")
                .path("/dictionaries/buyerRequirements.xhtml")
                .build();
    }

    /**
     * Справочник "Принятие груза".
     */
    @Bean
    public Workplace cargoAcceptanceTypesWorkplace() {
        return Workplace.builder()
                .id("dictionaries.cargoAcceptance")
                .path("/dictionaries/cargoAcceptanceTypes.xhtml")
                .build();
    }

    /**
     * Справочник "Пункты разгрузки".
     */
    @Bean
    public Workplace unloadPointsWorkplace() {
        return Workplace.builder()
                .id("dictionaries.unloadPoints")
                .path("/dictionaries/unloadPoints.xhtml")
                .build();
    }

    /**
     * Отчет "Параметры баррелизации".
     */
    @Bean
    public Workplace barrelParameters() {
        return Workplace.builder()
                .id("reports.barrelParameters")
                .path("/reports/barrelparameters/barrelParameters.xhtml")
                .build();
    }

    /**
     * Отчет "Движение товаров".
     */
    @Bean
    public Workplace productMovementsReportWorkplace() {
        return Workplace.builder()
                .id("reports.productMovements")
                .path("/reports/productmovements/productMovements.xhtml")
                .build();
    }

    /**
     * Отчет "Акт перевода масс".
     */
    @Bean
    public Workplace massTransferAct() {
        return Workplace.builder()
                .id("reports.massTransferAct")
                .path("/reports/masstransferact/massTransferAct.xhtml")
                .build();
    }

    /**
     * Отчет "Качество нефти".
     */
    @Bean
    public Workplace oilQuality() {
        return Workplace.builder()
                .id("reports.oilQuality")
                .path("/reports/oilquality/oilQuality.xhtml")
                .build();
    }

    /**
     * Отчет "Полный реестр отгрузок".
     */
    @Bean
    public Workplace fullRegisterShipmentData() {
        return Workplace.builder()
                .id("reports.fullRegisterShipmentData")
                .path("/reports/fullregistershipmentsdata/fullRegisterShipmentsData.xhtml")
                .build();
    }

    /**
     * Отчет "Танкерные отгрузки".
     */
    @Bean
    public Workplace tankerShipmentsReportWorkplace() {
        return Workplace.builder()
                .id("reports.tankerShipments")
                .path("/reports/tankershipments/tankerShipments.xhtml")
                .build();
    }

    /**
     * Отчет "Баланс отгрузок НПЗ".
     */
    @Bean
    public Workplace refineryShipmentsBalanceReportWorkplace() {
        return Workplace.builder()
                .id("reports.refineryShipmentsBalance")
                .path("/reports/refineryshipmentsbalance/refineryShipmentsBalance.xhtml")
                .build();
    }

    /**
     * Отчет "Сводка по экспорту".
     */
    @Bean
    public Workplace refineryExportSummaryReportWorkplace() {
        return Workplace.builder()
                .id("reports.exportSummary")
                .path("/reports/exportsummary/exportSummary.xhtml")
                .build();
    }

    /**
     * Отчет "Краткий реестр данных по отгрузкам".
     */
    @Bean
    public Workplace briefRegisterShipmentDataReportWorkplace() {
        return Workplace.builder()
                .id("reports.briefRegisterShipmentData")
                .path("/reports/briefregistershipmentdata/briefRegisterShipmentData.xhtml")
                .build();
    }

    /**
     * Отчет "Трубные поставки нефти".
     */
    @Bean
    public Workplace pipePipeOilSuppliesReportWorkplace() {
        return Workplace.builder()
                .id("reports.pipeOilSupplies")
                .path("/reports/pipeoilsupplies/pipeOilSupplies.xhtml")
                .build();
    }

    /**
     * Отчет "Оперативная сводка".
     */
    @Bean
    public Workplace operationSummaryReportWorkplace() {
        return Workplace.builder()
                .id("reports.operationSummary")
                .path("/reports/operationsummary/operationSummary.xhtml")
                .build();
    }

    /**
     * Отчет "Связанные партии".
     */
    @Bean
    public Workplace linkedPlanBatchesReportWorkplace() {
        return Workplace.builder()
                .id("reports.linkedPlanBatches")
                .path("/reports/linkedplanbatches/linkedPlanBatches.xhtml")
                .build();
    }

    /**
     * Отчет "Исполнение контрактов".
     */
    @Bean
    public Workplace contractEnforcementReportWorkplace() {
        return Workplace.builder()
                .id("reports.contractEnforcement")
                .path("/reports/contractenforcement/contractEnforcement.xhtml")
                .build();
    }

    /**
     * "Ограничения пользователей".
     */
    @Bean
    public Workplace userRestrictionsWorkplace() {
        return Workplace.builder()
                .id("settings.userRestrictions")
                .path("/administration/userRestrictions.xhtml")
                .build();
    }

    /**
     * Планирование "Заявки (нефть)".
     */
    @Bean
    public Workplace plannedOrdersByOilWorkplace() {
        return Workplace.builder()
                .id("planning.plannedOrdersByOil")
                .path("/planning/plannedOrdersByOil.xhtml")
                .build();
    }

    /**
     * Планирование "Заявки (нефтепродукты)".
     */
    @Bean
    public Workplace plannedOrdersByOilProductWorkplace() {
        return Workplace.builder()
                .id("planning.plannedOrdersByOilProduct")
                .path("/planning/plannedOrdersByOilProduct.xhtml")
                .build();
    }

    /**
     * Планирование "Загрузка прогнозов".
     */
    @Bean
    public Workplace forecastsProcessingWorkplace() {
        return Workplace.builder()
                .id("planning.forecastsProcessing")
                .path("/planning/forecastsProcessing.xhtml")
                .build();
    }
}
