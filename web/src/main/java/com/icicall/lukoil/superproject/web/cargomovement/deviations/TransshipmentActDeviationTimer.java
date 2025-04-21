package com.icicall.lukoil.superproject.web.cargomovement.deviations;

import com.icicall.ideal.portal.spring.core.mailingnotifications.events.MailingNotificationEvent;
import com.icicall.ideal.portal.spring.core.mailingnotifications.processors.MailingNotificationProcessor;
import com.icicall.lukoil.superproject.application.transshipmentacts.deviations.TransshipmentActDeviationService;
import com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.TRANSSHIPMENT_ACT_DEVIATION;

/**
 * Таймер, осуществляющий поиск Актов приема (Нефтепродукты, ж/д транспорт),
 * которые были сохранены/отредактированы в системе за последние 3 дня
 * (отсчет идет от запуска таймера, т.е. если сегодня 11 число, то будут искаться Акты от 8 числа),
 * и создающий задачу ({@link com.icicall.ideal.jobs.api.Job}) для рассылки пользователям.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActDeviationTimer {
    TransshipmentActDeviationService transshipmentActDeviationService;
    TransshipmentActDeviationMailingConverter transshipmentActDeviationMailingConverter;
    MailingNotificationProcessor defaultMailingNotificationProcessor;

    /**
     * Метод инициирует рассылку актов с отклонениями.
     * <br>
     * Планировщик отрабатывает каждый день в 00:01.
     */
    @Scheduled(cron = "${icicall.super.web.scheduling.transshipment-acts-deviation.cron}")
    public void mailingTransshipmentActDeviations() {
        var searchStartDate = LocalDate.now().minusDays(3).atStartOfDay();

        var actsWithDeviation = transshipmentActDeviationService.getDeviationActs(searchStartDate);

        if (CollectionUtils.isEmpty(actsWithDeviation)) {
            log.info("Transshipment acts with deviation were not found");
            return;
        }

        Map<TransshipmentActDeviationType, List<TransshipmentActDeviation>> convertedDeviationActs =
                transshipmentActDeviationMailingConverter.convert(actsWithDeviation);

        defaultMailingNotificationProcessor.process(buildMailingNotificationEvent(convertedDeviationActs));
    }

    private MailingNotificationEvent buildMailingNotificationEvent(
            Map<TransshipmentActDeviationType, List<TransshipmentActDeviation>> actsWithDeviation) {
        return new MailingNotificationEvent() {
            @Override
            public String getNotifyType() {
                return TRANSSHIPMENT_ACT_DEVIATION;
            }

            @Override
            public Map<String, Object> getFtlParameters() {
                Map<String, Object> parameters = new HashMap<>();

                parameters.put("deviationVolumeMirror", actsWithDeviation.get(TransshipmentActDeviationType.MIRROR));
                parameters.put("deviationVolumePercent", actsWithDeviation.get(TransshipmentActDeviationType.PERCENT));

                return parameters;
            }
        };
    }
}
