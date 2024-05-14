package com.icicall.lukoil.superproject.web.dictionaries.tariffs;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.tariffsections.TariffSectionService;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Comparator;
import java.util.UUID;

import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;
import static java.util.Comparator.reverseOrder;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TariffSectionEditor implements EditorController<TariffSectionDto> {

    final TariffSectionService tariffSectionService;
    final TariffEditor tariffEditor;

    @Getter
    TariffSectionDto tariffSection;

    @Override
    public void prepare(TariffSectionDto tariffSection) {
        this.tariffSection = tariffSection;

        this.tariffSection.getTariffs()
                .sort(getTariffComparator());

        tariffEditor.close();
    }

    public TariffDto createTariff() {
        return TariffDto.builder()
                .id(UUID.randomUUID())
                .tariffSection(tariffSection)
                .manually(true)
                .build();
    }

    @Override
    public void save() {
        tariffSectionService.save(tariffSection);
    }

    static Comparator<TariffDto> getTariffComparator() {
        return Comparator.<TariffDto, String>comparing(t -> t.getServiceType().getName(), naturalOrder())
                .thenComparing(TariffDto::getStartDate, nullsLast(reverseOrder()));
    }
}
