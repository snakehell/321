package com.icicall.lukoil.superproject.web.components.tankers;

import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Messages;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.ResourceBundle;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.components.tankers.TankerChooserNameHelper.getNameTemplateMatcher;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public abstract class AbstractTankerChooserManager {
    protected String nameTemplate;
    protected final ResourceBundle applicationBundle;
    final TankerService service;
    final ResourceBundle messagesBundle;

    public Collection<TankerDto> search(@NonNull TankerSearchCriteria searchCriteria) {
        String name = searchCriteria.getName();
        String imo = searchCriteria.getImo();
        String mmsi = searchCriteria.getMmsi();

        if ((!StringUtils.hasText(name) || name.length() < 3)
                && (!StringUtils.hasText(imo) || imo.length() < 3)
                && (!StringUtils.hasText(mmsi) || mmsi.length() < 3)) {

            String message = messagesBundle.getString("needAtLeastThreeSymbolForSearch");
            ToastAssistant.showError(message);
            Messages.addGlobalError(message);
            return Collections.emptyList();
        }

        setNameTemplate(searchCriteria);
        return service.getAll(searchCriteria)
                .stream()
                .sorted(TankerChooserNameHelper.getTankerComparator(name))
                .collect(Collectors.toList());
    }

    private void setNameTemplate(TankerSearchCriteria searchCriteria) {
        nameTemplate = searchCriteria.getName();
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
    protected String buildDisplayName(TankerDto tanker, String nameTemplate) {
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
                .map(tn -> buildHistoryDisplayName(tanker.getEnglishName()))
                .orElse("");
    }

    private String buildHistoryDisplayName(String englishName) {
        return String.format("%s (%s)", englishName, applicationBundle.getString("renamed"));
    }
}
