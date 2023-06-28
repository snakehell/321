package com.icicall.lukoil.superproject.web.inventories;

import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryReportDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySearchCriteria;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InventoriesManager implements Serializable {
    final InventoryService inventoryService;

    @Getter
    final Filters filters;

    @Getter
    List<InventoryReportDto> items;

    @PostConstruct
    public void update() {
        items = inventoryService.getReports(filters.toSearchCriteria());
    }

    public InventoryDto create() {
        return InventoryDto.builder()
                .date(LocalDate.now())
                .build();
    }

    public InventoryDto get(@NonNull UUID id) {
        return inventoryService.get(id);
    }

    public Collection<RequestHistory> getInventoryRequestHistory(UUID inventoryId) {
        if (inventoryId != null) {
            return inventoryService.getInventoryRequestHistory(inventoryId);
        }
        return Collections.emptyList();
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        LocalDate sinceDate;
        LocalDate tillDate;
        String numberTemplate;
        RouteNodeDto transshipmentPoint;
        MaterialTechnicalResourceNodeDto mtrNode;
        ContractDto salesContract;

        public Filters() {
            this.sinceDate = DateUtils.getStartOfCurrentMonth();
            this.tillDate = DateUtils.getEndOfCurrentMonth();
        }

        public InventorySearchCriteria toSearchCriteria() {
            return InventorySearchCriteria.builder()
                    .sinceDate(sinceDate)
                    .tillDate(tillDate)
                    .numberTemplate(numberTemplate)
                    .transshipmentPoint(transshipmentPoint)
                    .mtrNode(mtrNode)
                    .salesContract(salesContract)
                    .build();
        }
    }
}
