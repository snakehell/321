package com.icicall.lukoil.superproject.web.components.tankers;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.tankers.TankerNameDto;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.web.utils.Constants;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Function;
import java.util.function.Predicate;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerChooserManager {
    TankerService service;
    ResourceBundle applicationBundle;
    ResourceBundle messagesBundle;

    public List<TankerDto> search(@NonNull TankerSearchCriteria searchCriteria) {
        String name = searchCriteria.getName();
        String imo = searchCriteria.getImo();
        String mmsi = searchCriteria.getMmsi();

        if ((!StringUtils.hasText(name) || name.length() < 3)
                && (!StringUtils.hasText(imo) || imo.length() < 3)
                && (!StringUtils.hasText(mmsi) || mmsi.length() < 3)) {

            Toasts.showError(messagesBundle.getString("needAtLeastThreeSymbolForSearch"));
            return Collections.emptyList();
        }
        return service.getAll(searchCriteria);
    }

    /**
     * Отображает соответствующее название танкера в чузере в двух вариациях.<br>
     * - Если актуальное имя танкера подпадает под шаблон {@code nameTemplate}, то выводим актуальное имя танкера;<br>
     * - Если актуальное имя не подпадает под шаблон {@code nameTemplate},
     * то выводим актуальное имя танкера с постфиксом (Переименован).<br>
     * @param tanker - Текущий танкер для которого требуется вывести соответствующее наименование
     * @param nameTemplate - Шаблон поиска, который использовался в запросе
     * @param displayEnglishName - Признак, определяющий стратегию маппинга наименования танкера
     * @return Соответствующее наименование танкера на основе шаблона имени {@code nameTemplate}
     */
    public String getChooserOutputDisplay(TankerDto tanker, String nameTemplate, boolean displayEnglishName) {
        if (tanker == null) {
            return "";
        }

        if (!StringUtils.hasText(nameTemplate)) {
            return tanker.getEnglishName();
        }

        var tankerNames = tanker.getTankerNames();

        if (tankerNames == null || tankerNames.isEmpty()) {
            return "";
        }

        var lastElement = tankerNames.stream()
                .max(Comparator.comparing(TankerNameDto::getSinceDate))
                .get();

        Predicate<TankerNameDto> nameTemplateMatcher =
                tn -> tn.getEnglishName().matches(String.format(Constants.STRING_MATCHER_PATTERN_REGEX, nameTemplate))
                        || extractField(tn.getName(), Function.identity(), "")
                            .matches(String.format(Constants.STRING_MATCHER_PATTERN_REGEX, nameTemplate));

        Function<TankerNameDto, String> tankerNameExtractor = tn -> displayEnglishName
                ? lastElement.getEnglishName()
                : lastElement.getName();

        if (nameTemplateMatcher.test(lastElement)) {
            return tankerNameExtractor.apply(lastElement);
        }

        Function<TankerNameDto, String> tankerNameFormatStyleFunc = tn -> displayEnglishName
                ? getHistoryNameFormatter(tankerNameExtractor.apply(lastElement))
                : tankerNameExtractor.apply(lastElement);

        return tankerNames.stream()
                .filter(nameTemplateMatcher)
                .findAny()
                .map(tankerNameFormatStyleFunc)
                .orElse(tankerNameExtractor.apply(lastElement));
    }

    private String getHistoryNameFormatter(String tankerName) {
        return String.format("%s (%s)", tankerName, applicationBundle.getString("renamed"));
    }
}
