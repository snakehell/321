package com.icicall.lukoil.superproject.web.dictionaries.tariffs;

import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;

import static com.icicall.lukoil.superproject.web.dictionaries.tariffs.TariffSectionEditor.getTariffComparator;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TariffEditor {

    final TariffCopyStrategy tariffCopyStrategy;

    @Getter
    boolean opened;

    @Getter
    TariffDto tariff;

    public void prepare(TariffDto tariff) {
        this.tariff = tariffCopyStrategy.copy(tariff);
    }

    public void close() {
        opened = false;
    }

    public void open() {
        opened = true;
    }

    public void save() {
        var tariffs = tariff.getTariffSection().getTariffs();
        tariffs.remove(tariff);
        tariffs.add(tariff);

        tariffs.sort(getTariffComparator());

        Ajax.oncomplete("closeTariffSectionTariffEditor()");
    }
}
