package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.oiltypes.OilTypeService;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.TransferStatus;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlanBatchesManager implements Serializable {
    final PlanBatchService planBatchService;
    final ShipmentConditionService shipmentConditionService;
    final PlanBatchCopyStrategy copyStrategy;
    final OilTypeService oilTypeService;

    @Getter
    final Filters filters;

    @Getter
    List<PlanBatchReportDto> items;

    @Getter
    @Setter
    boolean allSelected;

    @Getter
    List<OilTypeDto> oilTypes;

    @Getter
    List<ShipmentConditionDto> shipmentConditions;

    @PostConstruct
    private void init() {
        shipmentConditions = shipmentConditionService.getAll();
        shipmentConditions.sort(Comparator.comparing(ShipmentConditionDto::getName));

        oilTypes = oilTypeService.getAll(OilTypeSearchCriteria.builder()
                .build());

        update();
    }

    public void update() {
        items = planBatchService.getReports(filters.toSearchCriteria());
    }

    public void onAllSelected() {
        items.forEach(i -> i.setSelected(allSelected));
    }

    public void onItemSelected() {
        allSelected = items.stream()
                .allMatch(PlanBatchReportDto::isSelected);
    }

    public PlanBatchDto get(Integer id) {
        return planBatchService.get(id);
    }

    public PlanBatchDto copy(Integer id) {
        return copyStrategy.copy(planBatchService.get(id));
    }

    public void onCargoTypeChange() {
        filters.setMtrNode(null);
        filters.setOilType(null);
    }

    @Component
    @ViewScoped
    @RequiredArgsConstructor
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        final User currentUser;
        String template;
        PlanBatchType planBatchType;
        CargoType cargoType;
        MaterialTechnicalResourceNodeDto mtrNode;
        OilTypeDto oilType;
        CounterpartyDto producer;
        SupplyDirectionDto supplyDirection;
        YearMonth shippingPeriod = YearMonth.now();
        ContractDto purchaseContract;
        ContractDto salesContract;
        ShipmentConditionDto shipmentCondition;
        String orderNumberTemplate;
        String paymentAssignmentNumberTemplate;
        String routeTelegramNumberTemplate;
        TransferStatus transferStatus;

        public PlanBatchSearchCriteria toSearchCriteria() {
            return PlanBatchSearchCriteria.builder()
                    .username(currentUser.getUsername())
                    .template(template)
                    .planBatchType(planBatchType)
                    .cargoType(cargoType)
                    .mtrNode(mtrNode)
                    .oilType(oilType)
                    .producer(producer)
                    .supplyDirection(supplyDirection)
                    .shippingPeriod(shippingPeriod)
                    .purchaseContract(purchaseContract)
                    .salesContract(salesContract)
                    .shipmentCondition(shipmentCondition)
                    .orderNumberTemplate(orderNumberTemplate)
                    .paymentAssignmentNumberTemplate(paymentAssignmentNumberTemplate)
                    .routeTelegramNumberTemplate(routeTelegramNumberTemplate)
                    .build();
        }
    }
}
