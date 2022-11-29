package com.icicall.lukoil.superproject.web.dictionaries.contracts;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;

@ViewScoped
@Component
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ContractEditor implements EditorController<ContractDto> {
    @Getter
    ContractDto contract;

    @Override
    public void prepare(ContractDto contract) {
        this.contract = contract;
    }

    @Override
    public void save() {
        throw new UnsupportedOperationException();
    }
}
