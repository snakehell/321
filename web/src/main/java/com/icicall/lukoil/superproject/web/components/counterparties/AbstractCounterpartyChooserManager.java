package com.icicall.lukoil.superproject.web.components.counterparties;

import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartySearchCriteria;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Messages;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.web.utils.Constants.STRING_CASE_INDEPENDENT_MATCHER_PATTERN_REGEX;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class AbstractCounterpartyChooserManager {
    CounterpartyService service;
    ResourceBundle messagesBundle;
    ResourceBundle applicationBundle;

    public List<CounterpartyDto> search(CounterpartySearchCriteria searchCriteria) {
        String template = searchCriteria.getNameTemplate();

        if ((!StringUtils.hasText(template) || template.length() < 3)
                && !StringUtils.hasText(searchCriteria.getCode())
                && CollectionUtils.isEmpty(searchCriteria.getRoles())) {

            String message = messagesBundle.getString("needAtLeastThreeSymbolForSearch");
            ToastAssistant.showError(message);
            Messages.addGlobalError(message);
            onSearchFailure(searchCriteria);
            return new ArrayList<>();
        }

        onSearchSuccessful(searchCriteria);
        return service.getAll(searchCriteria);
    }

    protected void onSearchFailure(CounterpartySearchCriteria searchCriteria) { }

    protected void onSearchSuccessful(CounterpartySearchCriteria searchCriteria) { }

    protected String buildDisplayName(CounterpartyDto counterparty) {
        if (StringUtils.hasText(counterparty.getEnglishName())) {
            return String.format("%s / %s", counterparty.getName(), counterparty.getEnglishName());
        }
        return counterparty.getName();
    }

    /**
     * Отображает наименование контрагента в чузере.<br>
     * - Если текущие наименования контрагента подходят под шаблон {@code nameTemplate},
     *   то выводим лэйбл вида "Наименование / Наименование на англ (при наличии)";<br>
     * - Если нет, то выводим лэйбл "Наименование / Наименование на англ (при наличии)" с постфиксом (Переименован).<br>
     * @param counterparty      контрагент
     * @param nameTemplate      шаблон поиска, который использовался в запросе
     * @param activeNameSign    признак поиска по актуальным наименованиям в запросе
     * @return                  лэйбл наименования контрагента.
     */
    protected String buildDisplayName(CounterpartyDto counterparty, String nameTemplate, boolean activeNameSign) {
        if (counterparty == null) {
            return "";
        }

        String displayName = buildDisplayName(counterparty);

        if (StringUtils.hasText(nameTemplate) && !activeNameSign) {
            String nameTemplateRegex = String.format(STRING_CASE_INDEPENDENT_MATCHER_PATTERN_REGEX, nameTemplate);

            if (notMatches(counterparty.getName(), nameTemplateRegex)
                    && notMatches(counterparty.getShortName(), nameTemplateRegex)
                    && notMatches(counterparty.getFullName(), nameTemplateRegex)
                    && notMatches(counterparty.getEnglishName(), nameTemplateRegex)) {
                return buildHistoryDisplayName(displayName);
            }
        }

        return displayName;
    }

    private boolean notMatches(String name, String nameTemplateRegex) {
        return !Objects.requireNonNullElse(name, "").matches(nameTemplateRegex);
    }

    private String buildHistoryDisplayName(String displayName) {
        return String.format("%s (%s)", displayName, applicationBundle.getString("renamed"));
    }
}
