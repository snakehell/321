package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.ideal.idealfaces.util.DateUtils;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlanningPeriodType;
import com.icicall.lukoil.superproject.common.web.utils.LocalizedNameProvider;
import com.icicall.lukoil.superproject.web.utils.FormatUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.util.CollectionUtils;

import java.time.Year;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.web.plannedorders.PlanningPeriodType.QUARTER;
import static com.icicall.lukoil.superproject.web.utils.FormatUtils.buildQuarterLabel;
import static java.text.MessageFormat.format;
import static java.time.Month.JANUARY;

/**
 * Период планирования.
 */
@Value
@AllArgsConstructor(staticName = "of")
public class PlanningPeriod implements LocalizedNameProvider {
    /**
     * Тип.
     */
    @NonNull
    PlanningPeriodType type;

    /**
     * Начало периода.
     */
    @NonNull
    YearMonth start;

    public static PlanningPeriod ofDefault() {
        return new PlanningPeriod(QUARTER, Year.now().atMonth(JANUARY));
    }

    /**
     * Метод для периода планирования по умолчанию в соответсвии со списком доступных типов.
     * @param availableTypes Доступные типы периода планирования.
     *                       Необходимо, чтобы коллекция содержала хотя бы один элемент.
     * @return Квартальный период планирования, если доступен, если нет - любой доступный.
     */
    public static PlanningPeriod ofDefault(List<PlanningPeriodType> availableTypes) {
        if (!CollectionUtils.isEmpty(availableTypes) && availableTypes.contains(QUARTER)) {
            return new PlanningPeriod(QUARTER, Year.now().atMonth(JANUARY));
        }

        return ofDefault();
    }

    public List<Partition> getPartitions() {
        return type.buildPartitions(start)
                .map(m -> new Partition(m, type))
                .toList();
    }

    public Partition getPartition(int partitionOrdinal) {
        return new Partition(type.getPartition(partitionOrdinal, start), type);
    }

    @Override
    public String getName() {
        return getLocalizedName(new Locale("ru"));
    }

    @Override
    public String getEnglishName() {
        return getLocalizedName(Locale.ENGLISH);
    }

    @Override
    public String getLocalizedName(@NonNull Locale locale) {
        return switch (type) {
            case MONTH -> FormatUtils.getLocalizedYearMonth(start, locale);
            case QUARTER -> buildQuarterLabel(
                    start.getMonth(), getBundle(locale)) + " " + buildYearLabel(start, locale);
            case YEAR -> buildYearLabel(start, locale);
        };
    }

    private static String buildYearLabel(YearMonth period, Locale locale) {
        return format(getBundle(locale).getString("year"), String.valueOf(period.getYear()));
    }

    private static ResourceBundle getBundle(Locale locale) {
        return ResourceBundle.getBundle("com.icicall.lukoil.superproject.web.PlanningPeriods", locale);
    }

    @Value
    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Partition implements LocalizedNameProvider {
        YearMonth start;
        @Getter(AccessLevel.PRIVATE)
        PlanningPeriodType type;

        @Override
        public String getName() {
            return getLocalizedName(new Locale("ru"));
        }

        @Override
        public String getEnglishName() {
            return getLocalizedName(Locale.ENGLISH);
        }

        @Override
        public String getLocalizedName(@NonNull Locale locale) {
            return switch (type) {
                case MONTH, QUARTER -> DateUtils.getFullStandaloneMonthName(start.getMonth(), locale);
                case YEAR -> buildQuarterLabel(start.getMonth(), getBundle(locale));
            };
        }
    }
}
