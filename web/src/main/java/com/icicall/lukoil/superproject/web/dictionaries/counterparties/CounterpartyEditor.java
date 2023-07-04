package com.icicall.lukoil.superproject.web.dictionaries.counterparties;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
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
public class CounterpartyEditor implements EditorController<CounterpartyDto> {
    final CounterpartyService counterpartyService;

    @Getter
    CounterpartyDto counterparty;

    @Override
    public void prepare(CounterpartyDto counterparty) {
        this.counterparty = counterparty;
    }

    @Override
    public void save() {
        counterpartyService.save(counterparty);
    }
}
