package com.icicall.lukoil.superproject.web.components.plannedorders;

import com.icicall.lukoil.superproject.common.web.plannedorders.PlanningPeriodType;
import com.icicall.lukoil.superproject.web.plannedorders.PlanningPeriod;
import com.icicall.lukoil.superproject.web.utils.FormatUtils;
import lombok.val;
import org.omnifaces.util.Ajax;

import javax.faces.component.FacesComponent;
import javax.faces.component.NamingContainer;
import javax.faces.component.UIInput;
import javax.faces.component.UINamingContainer;
import javax.faces.context.FacesContext;
import javax.faces.convert.ConverterException;
import java.io.IOException;
import java.time.Month;
import java.time.Year;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.IntStream;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.web.utils.Constants.WHITESPACE;
import static java.time.Month.JANUARY;

@FacesComponent(PlanningPeriodChooser.COMPONENT_TYPE)
public class PlanningPeriodChooser extends UIInput implements NamingContainer {
    static final String COMPONENT_TYPE = "com.icicall.lukoil.superproject.web.components.planning"
            + ".PlanningPeriodChooser";

    @Override
    public String getFamily() {
        return UINamingContainer.COMPONENT_FAMILY;
    }

    @Override
    public void encodeBegin(FacesContext context) throws IOException {
        PlanningPeriod planningPeriod = Optional.ofNullable((PlanningPeriod) getValue())
                .orElseGet(PlanningPeriod::ofDefault);
        updateYears();
        initQuarters();
        setParameters(planningPeriod);

        super.encodeBegin(context);
    }

    private void setParameters(PlanningPeriod planningPeriod) {
        val availableTypes = (List<PlanningPeriodType>) getAttributes().get("periodTypes");

        if (availableTypes != null && !availableTypes.contains(planningPeriod.getType())) {
            planningPeriod = PlanningPeriod.ofDefault(availableTypes);
        }

        val start = planningPeriod.getStart();

        setMonth(start.getMonth());
        setYear(start.getYear());
        setPlanningPeriodType(planningPeriod.getType());
    }

    @Override
    public Object getSubmittedValue() {
        String typeValue = (String) extractField(getTypeSelectInput(), UIInput::getSubmittedValue);
        if (typeValue == null) {
            return null;
        }

        YearMonth start = Year.now().atMonth(JANUARY);
        PlanningPeriodType type = Enum.valueOf(PlanningPeriodType.class, typeValue);

        switch (type) {
            case YEAR -> {
                String yearValue = (String) extractField(getYearSelectInput(), UIInput::getSubmittedValue);
                if (yearValue != null) {
                    start = YearMonth.of(Integer.parseInt(yearValue), JANUARY);
                }
            }
            case QUARTER -> {
                String yearValue = (String) extractField(getYearSelectInput(), UIInput::getSubmittedValue);
                String quarterValue = (String) extractField(getQuarterSelectInput(), UIInput::getSubmittedValue);

                if (yearValue != null && quarterValue != null) {
                    start = YearMonth.of(Integer.parseInt(yearValue), Month.valueOf(quarterValue));
                }
            }
            case MONTH -> {
                String yearMonthValue = (String) extractField(getYearMonthSelectInput(), UIInput::getSubmittedValue);

                if (yearMonthValue != null) {
                    start = YearMonth.parse(yearMonthValue);
                }
            }

            default -> { }
        }

        return start + WHITESPACE + type;
    }

    @Override
    public Object getConvertedValue(FacesContext context, Object submittedValue) throws ConverterException {
        String value = (String) submittedValue;
        val periodParts = value.split(WHITESPACE);

        return PlanningPeriod.of(
                Enum.valueOf(PlanningPeriodType.class, periodParts[1]), YearMonth.parse(periodParts[0]));
    }

    public PlanningPeriodType getPlanningPeriodType() {
        return (PlanningPeriodType) getStateHelper().eval(PropertyKeys.planningPeriodType);
    }

    public void setPlanningPeriodType(PlanningPeriodType type) {
        getStateHelper().put(PropertyKeys.planningPeriodType, type);
    }

    private Month getMonth() {
        return (Month) getStateHelper().eval(PropertyKeys.selectedMonth);
    }

    private void setMonth(Month month) {
        getStateHelper().put(PropertyKeys.selectedMonth, month);
    }

    public Month getQuarter() {
        return getMonth();
    }

    public void setQuarter(Month quarterMonth) {
        setMonth(quarterMonth);
    }

    public YearMonth getPeriod() {
        return YearMonth.of(getYear(), getMonth());
    }

    public void setPeriod(YearMonth period) {
        setYear(period.getYear());
        setMonth(period.getMonth());
    }

    public Integer getYear() {
        return (Integer) getStateHelper().eval(PropertyKeys.selectedYear);
    }

    public void setYear(Integer year) {
        getStateHelper().put(PropertyKeys.selectedYear, year);
        updateYears();
    }

    public int[] getAvailableYears() {
        return (int[]) getStateHelper().eval(PropertyKeys.availableYears);
    }

    private void setAvailableYears(int[] years) {
        getStateHelper().put(PropertyKeys.availableYears, years);
    }

    public List<Month> getAvailableQuarters() {
        return (List<Month>) getStateHelper().eval(PropertyKeys.availableQuarters);
    }

    private void setAvailableQuarters(List<Month> quarters) {
        getStateHelper().put(PropertyKeys.availableQuarters, quarters);
    }

    public List<PlanningPeriodType> getTypes() {
        return List.of(PlanningPeriodType.values());
    }

    private void updateYears() {
        val currentYear = getYear();
        if (currentYear == null) {
            return;
        }

        int startYear = currentYear - 10;
        int endYear = currentYear + 5;

        IntStream yearsStream = IntStream.rangeClosed(startYear, endYear);
        setAvailableYears(yearsStream.toArray());
    }

    private void initQuarters() {
        List<Month> months = Arrays.stream(Month.values())
                .map(Month::firstMonthOfQuarter)
                .distinct()
                .toList();
        setAvailableQuarters(months);
    }

    public void onPeriodTypeChange() {
        val type = getPlanningPeriodType();
        if (type == null) {
            return;
        }

        switch (type) {
            case YEAR -> {
                setMonth(JANUARY);
                setYear(getYear());
            }
            case QUARTER -> {
                setMonth(getMonth().firstMonthOfQuarter());
                setYear(getYear());
            }

            default -> { }
        }
        updateYears();
        executeOnChangeIfExists();
    }

    public void onYearsChange() {
        updateYears();
        executeOnChangeIfExists();
    }

    public void onQuarterChange() {
        executeOnChangeIfExists();
    }

    public boolean isMonthType() {
        return getPlanningPeriodType() == PlanningPeriodType.MONTH;
    }

    public boolean isQuarterType() {
        return getPlanningPeriodType() == PlanningPeriodType.QUARTER;
    }

    public boolean isYearType() {
        return  getPlanningPeriodType() == PlanningPeriodType.YEAR;
    }

    public void executeOnChangeIfExists() {
        if (getOnChange() != null) {
            Ajax.oncomplete(getOnChange());
        }
    }

    public String getQuarterLabel(Month quarterFirstMonth) {
        Locale locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();

        return FormatUtils.buildQuarterLabel(quarterFirstMonth, getBundle(locale));
    }

    private String getOnChange() {
        return (String) getAttributes().get("onChange");
    }

    private UIInput getYearMonthSelectInput() {
        return ((UIInput) findComponent("yearMonthSelection"));
    }

    private UIInput getQuarterSelectInput() {
        return ((UIInput) findComponent("quarterSelection:selectId"));
    }

    private UIInput getYearSelectInput() {
        return ((UIInput) findComponent("yearSelection:selectId"));
    }

    private UIInput getTypeSelectInput() {
        return ((UIInput) findComponent("planningPeriodTypeSelection:selectId"));
    }

    private ResourceBundle getBundle(Locale locale) {
        return ResourceBundle.getBundle("com.icicall.lukoil.superproject.web.PlanningPeriods", locale);
    }

    private enum PropertyKeys {
        planningPeriodType,
        selectedMonth,
        selectedYear,
        availableYears,
        availableQuarters
    }
}
