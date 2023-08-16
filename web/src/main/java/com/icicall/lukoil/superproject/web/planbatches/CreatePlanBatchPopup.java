package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.lukoil.superproject.application.businessoperations.BusinessOperationService;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;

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
    final CounterpartyService counterpartyService;
    final BusinessOperationService businessOperationService;

    @Getter
    @Setter
    PlanBatchType planBatchType;

    @Getter
    @Setter
    BusinessOperationDto businessOperation;

    @Getter
    List<BusinessOperationDto> businessOperations;

    public boolean prepare() {
        planBatchType = null;
        businessOperation = null;
        businessOperations = Collections.emptyList();
        return true;
    }

    public void onPlanBatchTypeChange() {
        if (planBatchType == null) {
            businessOperation = null;
            businessOperations = Collections.emptyList();
            return;
        }

        businessOperations = businessOperationService.getAllByPlanBatchType(planBatchType);
    }

    public PlanBatchDto createPlanBatch() {
        Ajax.oncomplete("M.Modal.getInstance(document.getElementById('createPlanBatchPopup')).close();");

        CounterpartyDto consignor =
                counterpartyService.getByCode(KsssCodeConstants.Counterparties.LUKOIL_COUNTERPARTY_CODE);

        return PlanBatchDto.builder()
                .creationDate(LocalDate.now())
                .shippingPeriod(YearMonth.now())
                .planBatchType(planBatchType)
                .businessOperation(businessOperation)
                .consignor(consignor)
                .build();
    }
}
