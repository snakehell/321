package com.icicall.lukoil.superproject.web.dictionaries.tariffs;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.tariffs.TariffService;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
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
public class TariffEditor implements EditorController<TariffDto> {
    TariffService tariffService;

    @Getter
    TariffDto tariff;

    @Override
    public void prepare(TariffDto tariff) {
        this.tariff = tariff;
    }

    @Override
    public void save() {
        tariffService.save(tariff);
    }
}
