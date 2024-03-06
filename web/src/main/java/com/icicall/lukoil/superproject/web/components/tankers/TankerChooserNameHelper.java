package com.icicall.lukoil.superproject.web.components.tankers;

import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.web.utils.Constants;
import org.springframework.util.StringUtils;

import java.util.Comparator;
import java.util.function.BiPredicate;
import java.util.function.Function;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

public class TankerChooserNameHelper {
    protected static Comparator<TankerDto> getTankerComparator(String nameTemplate) {
        return Comparator.<TankerDto, Integer>comparing(tanker ->
                        TankerChooserNameHelper.isNameTemplateMatches(tanker, nameTemplate))
                .thenComparing(TankerDto::getEnglishName, String.CASE_INSENSITIVE_ORDER);
    }

    private static int isNameTemplateMatches(TankerDto tanker, String nameTemplate) {
        if (!StringUtils.hasText(nameTemplate)) {
            return -1;
        }

        BiPredicate<String, String> nameTemplateMatcher = getNameTemplateMatcher(nameTemplate);

        return nameTemplateMatcher.test(tanker.getEnglishName(), tanker.getName()) ? -1 : 1;
    }

    protected static BiPredicate<String, String> getNameTemplateMatcher(String nameTemplate) {
        return (englishName, name) -> englishName.matches(
                String.format(Constants.STRING_CASE_INDEPENDENT_MATCHER_PATTERN_REGEX, nameTemplate))
                    || extractField(name, Function.identity(), "")
                .matches(String.format(Constants.STRING_CASE_INDEPENDENT_MATCHER_PATTERN_REGEX, nameTemplate));
    }
}
