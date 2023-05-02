package com.icicall.lukoil.superproject.web.dictionaries.tariffs;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.oiltypes.OilTypeService;
import com.icicall.lukoil.superproject.application.tariffs.TariffService;
import com.icicall.lukoil.superproject.application.tariffs.TariffsReportQuery;
import com.icicall.lukoil.superproject.application.tariffsections.TariffSectionService;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffReportDto;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffReportSearchCriteria;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.reverseOrder;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TariffManager {

    final TariffsReportQuery tariffsReportQuery;
    final TariffSectionService tariffSectionService;
    final TariffService tariffService;
    final OilTypeService oilTypeService;

    @Getter
    final Filters filters;

    @Getter
    List<TariffReportDto> items;

    @Getter
    List<OilTypeDto> oilTypes;

    @PostConstruct
    private void init() {
        oilTypes = oilTypeService.getAll(OilTypeSearchCriteria.builder()
                .build());

        update();
    }

    public void update() {
        items = tariffsReportQuery.perform(filters.toSearchCriteria())
                .stream()
                .sorted(getTariffSectionComparator())
                .collect(Collectors.toList());
    }

    public String getTariffRows(UUID tariffSectionId) {
        long tariffRowQuantity = items.stream()
                .filter(t -> t.getTariffSectionId().equals(tariffSectionId))
                .count();

        return Long.toString(tariffRowQuantity);
    }

    private Comparator<TariffReportDto> getTariffSectionComparator() {
        return Comparator.comparing(TariffReportDto::getName, naturalOrder())
                .thenComparing(TariffReportDto::getServiceTypeName, naturalOrder())
                .thenComparing(TariffReportDto::getStartDate, reverseOrder());
    }

    public TariffSectionDto getTariffSection(UUID id) {
        return tariffSectionService.get(id);
    }

    public TariffDto getTariff(UUID id) {
        return tariffService.get(id);
    }

    public String getTariffSectionGroupedColumnDefinition(TariffSectionDto tariffSection) {
        return tariffSection.getName().concat(" / ").concat(tariffSection.getServiceProvider().getName());
    }

    @Component
    @ViewScoped
    @RequiredArgsConstructor
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        final User currentUser;
        CargoType cargoType;
        LocalDate sinceDate;
        LocalDate tillDate;
        String tariffSection;
        CounterpartyDto serviceProvider;
        MaterialTechnicalResourceNodeDto mtrNode;
        OilTypeDto oilType;
        CounterpartyDto manufacturer;
        Boolean active;

        public TariffReportSearchCriteria toSearchCriteria() {
            return TariffReportSearchCriteria.builder()
                    .cargoType(cargoType)
                    .sinceDate(sinceDate)
                    .tillDate(tillDate)
                    .tariffSection(tariffSection)
                    .serviceProvider(serviceProvider)
                    .active(active)
                    .username(currentUser.getUsername())
                    .build();
        }
    }
}
