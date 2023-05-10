package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlanBatchEditor implements EditorController<PlanBatchDto> {
    @Getter
    PlanBatchDto planBatchDto;

    @Override
    public void prepare(PlanBatchDto planBatchDto) {
        this.planBatchDto = planBatchDto;
    }

    @Override
    public void save() {
    }
}
