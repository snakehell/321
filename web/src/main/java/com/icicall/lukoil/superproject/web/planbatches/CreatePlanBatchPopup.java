package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.web.businessoperations.BusinessOperations;
import com.icicall.lukoil.superproject.web.utils.AvailableCargoTypes;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collections;
import java.util.List;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreatePlanBatchPopup implements Serializable {
    final BusinessOperations businessOperationsKeeper;
    final AvailableCargoTypes availableCargoTypes;

    @Getter
    @Setter
    PlanBatchType planBatchType;

    @Getter
    @Setter
    BusinessOperationDto businessOperation;

    @Getter
    @Setter
    CargoType cargoType;

    @Getter
    List<BusinessOperationDto> businessOperations;

    @Getter
    List<CargoType> cargoTypes = Collections.emptyList();

    public boolean prepare() {
        if (availableCargoTypes.isAvailable(CargoType.OIL_PRODUCT)
                && availableCargoTypes.getValues().size() == 1) {

            planBatchType = PlanBatchType.OIL_PRODUCTS;
        } else {
            planBatchType = null;
        }

        onPlanBatchTypeChange();
        return true;
    }

    public void onPlanBatchTypeChange() {
        if (planBatchType == null) {
            businessOperation = null;
            businessOperations = Collections.emptyList();
            cargoTypes = Collections.emptyList();
            return;
        }

        businessOperations = businessOperationsKeeper.getValuesFilteredByPlanBatchType(planBatchType);

        if (!CollectionUtils.isEmpty(businessOperations)) {
            businessOperation = businessOperations.get(0);
            updateCargoType();
        }
    }

    public void onBusinessOperationChange() {
        updateCargoType();
    }

    private void updateCargoType() {
        if (businessOperation == null) {
            cargoTypes = Collections.emptyList();
            return;
        }

        cargoTypes = availableCargoTypes.getValuesByBusinessOperation(businessOperation);

        if (!CollectionUtils.isEmpty(cargoTypes)) {
            cargoType = cargoTypes.get(0);
        }
    }

    public PlanBatchDto createPlanBatch() {
        String closePopup = "M.Modal.getInstance(document.getElementById('createPlanBatchPopup')).close();";
        String clickOnGeneralTab = "document.getElementsByClassName('generalInfoTabLink')[0].click();";
        Ajax.oncomplete(closePopup + clickOnGeneralTab);

        return PlanBatchDto.builder()
                .creationDate(LocalDate.now())
                .shippingPeriod(YearMonth.now())
                .planBatchType(planBatchType)
                .businessOperation(businessOperation)
                .cargoType(cargoType)
                .build();
    }
}
