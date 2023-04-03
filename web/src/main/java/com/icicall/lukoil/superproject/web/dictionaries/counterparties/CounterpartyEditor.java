package com.icicall.lukoil.superproject.web.dictionaries.counterparties;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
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
public class CounterpartyEditor implements EditorController<CounterpartyDto> {
    @Getter
    CounterpartyDto counterparty;

    @Override
    public void prepare(CounterpartyDto counterparty) {
        this.counterparty = counterparty;
    }

    @Override
    public void save() {
        throw new UnsupportedOperationException();
    }
}
