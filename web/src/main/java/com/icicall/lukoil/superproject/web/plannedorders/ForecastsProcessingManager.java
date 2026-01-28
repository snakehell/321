package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.ideal.idealfaces.components.settingstemplates.IFilters;
import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.externalencodingdictionaries.ExternalEncodingDictionaryService;
import com.icicall.lukoil.superproject.application.plannedorders.PlannedOrderService;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrdersSearchCriteria;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlanningPeriodType;
import com.icicall.lukoil.superproject.web.converters.filterconverters.PlanningPeriodFilterConverter;
import com.icicall.lukoil.superproject.web.plannedorders.uploading.PlannedOrderUploadContext;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL;
import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL_PRODUCT;
import static com.icicall.lukoil.superproject.common.web.plannedorders.PlanningPeriodType.QUARTER;
import static com.icicall.lukoil.superproject.common.web.plannedorders.PlanningPeriodType.YEAR;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ForecastsProcessingManager {

    final PlannedOrderService plannedOrderService;
    final ForecastsProcessingRowsConverter converter;

    @Getter
    final Filters filters;

    @Getter
    final List<CargoType> availableCargoTypes = List.of(OIL, OIL_PRODUCT);

    @Getter
    final List<ForecastsProcessingRowItem> items = new ArrayList<>();

    PlannedOrderDto chosenPlannedOrder;
    boolean dataLoaded;

    public ForecastsProcessingManager(PlannedOrderService plannedOrderService,
                                      ResourceBundle forecastsProcessingBundle,
                                      ExternalEncodingDictionaryService externalEncodingDictionaryService,
                                      Filters filters) {

        this.plannedOrderService = plannedOrderService;
        this.filters = filters;
        this.converter = new ForecastsProcessingRowsConverter(forecastsProcessingBundle,
                externalEncodingDictionaryService);
    }

    public void update() {
        dataLoaded = true;
        filters.handleVersions();
        chosenPlannedOrder = plannedOrderService.find(filters.toSearchCriteria())
                .orElse(null);

        fillItems();
        filters.save();
    }

    private void fillItems() {
        items.clear();
        if (chosenPlannedOrder != null) {
            items.addAll(converter.convert(chosenPlannedOrder));
        }
    }

    public List<PlanningPeriod.Partition> getPartitions() {
        return chosenPlannedOrder != null
                ? PlanningPeriod.of(chosenPlannedOrder.getType(), chosenPlannedOrder.getPeriod()).getPartitions()
                : filters.getPlanningPeriod().getPartitions();
    }

    public void setupAfterUploading() {
        filters.fillVersions();
        update();
    }

    public boolean isUploadAvailable() {
        return isCreatable() || isEditable();
    }

    public boolean isCreatable() {
        return dataLoaded && !isPlannedOrderExists();
    }

    /**
     * Проверяет, доступен ли элемент для редактирования.
     * Важно: метод предполагает, что если заявка существует (isPlannedOrderExists() == true),
     * то данные уже загружены (dataLoaded == true). Это гарантируется логикой работы приложения.
     */
    public boolean isEditable() {
        return isPlannedOrderExists()
                && filters.getLastVersion().equals(chosenPlannedOrder.getChangeNumber());
    }

    public boolean isCorrectionAvailable() {
        return filters.getPlanningPeriod().getType() == YEAR && isEditable();
    }

    private boolean isPlannedOrderExists() {
        return chosenPlannedOrder != null;
    }

    public PlannedOrderUploadContext buildContext() {
        return buildContext(filters.getVersion());
    }

    private PlannedOrderUploadContext buildContext(int version) {
        return new PlannedOrderUploadContext(filters.getPlanningPeriod(), filters.getCargoType(), version);
    }

    public PlannedOrderUploadContext buildCorrectionContext() {
        return buildContext(filters.getVersion() + 1);
    }

    public void onVersionChange() {
        onFiltersClear();
    }

    public void onPeriodChange() {
        onFiltersClear();
        filters.fillVersions();
    }

    public void onCargoTypeChange() {
        onFiltersClear();
        filters.fillVersions();
    }

    public void onFiltersClear() {
        dataLoaded = false;
        chosenPlannedOrder = null;
        items.clear();
    }

    public Integer getColspan(ForecastsProcessingRowItem item) {
        return item != null && item.isSummaryHeader()
                ? 2 + chosenPlannedOrder.getType().partitionsCount()
                : 1;
    }

    public String getColumnBundleKey() {
        return extractField(chosenPlannedOrder, PlannedOrderDto::getCargoType, filters.getCargoType()) == CargoType.OIL
                ? "producerRouteNodeSalesPlace"
                : "productProducerRouteNodeSalesPlace";
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements IFilters, Serializable {
        final List<PlanningPeriodType> availablePeriodTypes = List.of(QUARTER, YEAR);
        final WorkplaceSettingsHolder workplaceSettings;
        final WorkplaceFilter<PlanningPeriod> planningPeriodFilter;
        final WorkplaceFilter<CargoType> cargoTypeFilter;
        final PlannedOrderService plannedOrderService;
        final List<Integer> versions = new ArrayList<>();

        PlanningPeriod planningPeriod;
        int version;
        CargoType cargoType;

        protected Filters(WorkplaceSettingsHolder workplaceSettings,
                          PlannedOrderService plannedOrderService,
                          PlanningPeriodFilterConverter planningPeriodFilterConverter) {
            this.workplaceSettings = workplaceSettings;
            this.plannedOrderService = plannedOrderService;

            planningPeriodFilter = new WorkplaceFilter<>("planningPeriodFilter", planningPeriodFilterConverter);
            cargoTypeFilter = WorkplaceFilter.ofEnum("cargoTypeFilter", CargoType.class);

            setFiltersValues();
        }

        @Override
        public void setFiltersValues() {
            planningPeriod = workplaceSettings.getFilterValue(planningPeriodFilter)
                    .orElseGet(this::buildDefaultPlanningPeriod);
            cargoType = workplaceSettings.getFilterValue(cargoTypeFilter)
                    .orElse(OIL);

            fillVersions();
        }

        @Override
        public void save() {
            workplaceSettings.setFilterValue(planningPeriodFilter, planningPeriod);
            workplaceSettings.setFilterValue(cargoTypeFilter, cargoType);
            workplaceSettings.save();
        }

        @Override
        public void clear() {
            planningPeriod = buildDefaultPlanningPeriod();
            cargoType = OIL;
            fillVersions();

            Ajax.oncomplete("onFiltersClear();");
        }

        public boolean isCorrection() {
            return version != 0;
        }

        private void handleVersions() {
            getCurrentVersions();

            if (!versions.contains(version)) {
                version = getLastVersion();
            }
        }

        private void fillVersions() {
            getCurrentVersions();
            version = getLastVersion();
        }

        private void getCurrentVersions() {
            versions.clear();

            val searchCriteria = PlannedOrdersSearchCriteria.builder()
                    .cargoType(cargoType)
                    .type(planningPeriod.getType())
                    .period(planningPeriod.getStart())
                    .build();

            Collection<Integer> versions = plannedOrderService.getVersions(searchCriteria);

            this.versions.addAll(versions.isEmpty()
                    ? List.of(0)
                    : versions.stream()
                    .sorted(Comparator.reverseOrder())
                    .collect(Collectors.toCollection(ArrayList::new)));
        }

        private Integer getLastVersion() {
            return versions.stream()
                    .max(Integer::compareTo)
                    .orElseThrow(() -> new NoSuchElementException("No versions available"));
        }

        private PlanningPeriod buildDefaultPlanningPeriod() {
            return PlanningPeriod.ofDefault(availablePeriodTypes);
        }

        public PlannedOrdersSearchCriteria toSearchCriteria() {
            return PlannedOrdersSearchCriteria.builder()
                    .version(version)
                    .cargoType(cargoType)
                    .type(planningPeriod.getType())
                    .period(planningPeriod.getStart())
                    .build();
        }
    }
}
