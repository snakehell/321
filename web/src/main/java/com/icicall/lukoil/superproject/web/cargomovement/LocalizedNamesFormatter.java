package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.lukoil.superproject.common.web.utils.LocalizedNameProvider;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collection;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.ELLIPSIS;
import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_SEPARATOR;

/**
 * Компонент для формирования отображаемых строк на основе коллекции объектов,
 * имплементирующих {@link LocalizedNameProvider}.
 * Используется для отображения локализованных наименований в столбцах "Пункт отправления" и "Производитель"
 * в рабочем месте и печатных формах "Движение грузов".
 * При количестве элементов > 2 возвращает "...".
 * Сортирует элементы коллекции в лексикографическом порядке.
 */
@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LocalizedNamesFormatter {

    LocaleController localeController;

    public String format(@NonNull Collection<LocalizedNameProvider> items) {
        return format(items, LINE_SEPARATOR);
    }

    public String format(@NonNull Collection<LocalizedNameProvider> items, String separator) {
        if (items.size() > 2) {
            return ELLIPSIS;
        }

        return items.stream()
                .map(item -> item.getLocalizedName(localeController.getLocale()))
                .sorted()
                .collect(Collectors.joining(separator));
    }
}
