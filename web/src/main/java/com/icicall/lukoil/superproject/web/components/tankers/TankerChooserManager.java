package com.icicall.lukoil.superproject.web.components.tankers;

import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.components.tankers.TankerChooserNameHelper.getNameTemplateMatcher;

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

            ToastAssistant.showError(messagesBundle.getString("needAtLeastThreeSymbolForSearch"));
            return Collections.emptyList();
        }
        return service.getAll(searchCriteria)
                .stream()
                .sorted(TankerChooserNameHelper.getTankerComparator(name))
                .collect(Collectors.toList());
    }

    /**
     * Отображает соответствующее название танкера в чузере в двух вариациях.<br>
     * - Если актуальное имя танкера подпадает под шаблон {@code nameTemplate}, то выводим актуальное имя танкера;<br>
     * - Если актуальное имя не подпадает под шаблон {@code nameTemplate},
     * то выводим актуальное имя танкера с постфиксом (Переименован).<br>
     * @param tanker - Текущий танкер для которого требуется вывести соответствующее наименование
     * @param nameTemplate - Шаблон поиска, который использовался в запросе
     * @return Соответствующее наименование танкера.
     */
    public String getChooserOutputDisplay(TankerDto tanker, String nameTemplate) {
        if (tanker == null) {
            return "";
        }

        BiPredicate<String, String> nameTemplateMatcher = getNameTemplateMatcher(nameTemplate);

        if (!StringUtils.hasText(nameTemplate) || nameTemplateMatcher.test(tanker.getEnglishName(), tanker.getName())) {
            return tanker.getEnglishName();
        }

        return tanker.getTankerNames()
                .stream()
                .filter(tn -> nameTemplateMatcher.test(tn.getEnglishName(), tn.getName()))
                .findAny()
                .map(tn -> getHistoryNameFormatter(tanker.getEnglishName()))
                .orElse("");
    }

    private String getHistoryNameFormatter(String tankerName) {
        return String.format("%s (%s)", tankerName, applicationBundle.getString("renamed"));
    }
}
