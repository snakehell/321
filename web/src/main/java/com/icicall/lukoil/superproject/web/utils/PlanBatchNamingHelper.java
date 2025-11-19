package com.icicall.lukoil.superproject.web.utils;

import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collection;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.StringJoiner;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.web.utils.FormatUtils.getLocalizedYearMonth;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchNamingHelper {

    ResourceBundle applicationBundle;
    LocaleController localeController;

    public String getName(Collection<DocumentInfo> planBatches) {
        if (CollectionUtils.isEmpty(planBatches)) {
            return null;
        }

        return planBatches.stream()
                .map(this::getName)
                .collect(Collectors.joining("; "));
    }

    private String getName(DocumentInfo planBatchInfo) {
        return MessageFormat.format(applicationBundle.getString("planBatchNumberFormat"),
                String.valueOf(planBatchInfo.getNumber()),
                getFormattedDate(planBatchInfo.getDate()));
    }

    public String getFormattedDate(LocalDate date) {
        return Optional.ofNullable(date)
                .map(d -> getLocalizedYearMonth(YearMonth.from(d), localeController.getLocale()))
                .orElse(null);
    }

    public String getPlanBatchName(PlanBatchDto planBatch) {
        if (planBatch == null) {
            return null;
        }

        StringJoiner joiner = new StringJoiner(", ");

        joiner.add(planBatch.getId().toString());
        joiner.add(planBatch.getShippingPeriod().toString());

        String routeTelegramNumber = extractField(planBatch.getShippingDocument(),
                ShippingDocumentDto::getRouteTelegramNumber);
        if (!StringUtils.isBlank(routeTelegramNumber)) {
            joiner.add(routeTelegramNumber);
        }

        return joiner.toString();
    }
}
