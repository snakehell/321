package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.ideal.portal.spring.core.mailingnotifications.events.MailingNotificationEvent;
import com.icicall.ideal.portal.spring.core.mailingnotifications.processors.MailingNotificationProcessor;
import com.icicall.lukoil.superproject.common.uploads.transshipmentacts.Action;
import com.icicall.lukoil.superproject.common.uploads.transshipmentacts.ProcessedAct;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.TRANSSHIPMENT_ACTS_FILE_UPLOAD;
import static com.icicall.lukoil.superproject.common.web.cargomovement.ActionType.DISPATCH;
import static com.icicall.lukoil.superproject.common.web.cargomovement.ActionType.RECEIPT;
import static java.util.Comparator.nullsLast;
import static java.util.Comparator.reverseOrder;

@Component
@RequiredArgsConstructor
public class TransshipmentActsFileUploadEventProcessor {

    private final MailingNotificationProcessor defaultMailingNotificationProcessor;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void processTransshipmentActsFileUploadEvent(TransshipmentActsFileUploadEvent event) {
        defaultMailingNotificationProcessor.process(buildMailingNotificationEvent(event));
    }

    private MailingNotificationEvent buildMailingNotificationEvent(TransshipmentActsFileUploadEvent event) {
        return new MailingNotificationEvent() {
            @Override
            public String getNotifyType() {
                return TRANSSHIPMENT_ACTS_FILE_UPLOAD;
            }

            @Override
            public Map<String, Object> getFtlParameters() {
                Map<String, Object> parameters = new HashMap<>();

                parameters.put("uploadDateTime", event.getUploadDateTime());
                parameters.put("fullName", event.getFullName());
                parameters.put("fileName", event.getFileName());
                parameters.put("createdDispatches", filterActs(event, DISPATCH, this::isCreated));
                parameters.put("createdReceipts", filterActs(event, RECEIPT, this::isCreated));
                parameters.put("updatedDispatches", filterActs(event, DISPATCH, this::isUpdated));
                parameters.put("updatedReceipts", filterActs(event, RECEIPT, this::isUpdated));
                parameters.put("errorDispatches", filterActs(event, DISPATCH, this::isError));
                parameters.put("errorReceipts", filterActs(event, RECEIPT, this::isError));
                parameters.put("errors", event.getErrors());

                return parameters;
            }

            private Collection<ProcessedAct> filterActs(
                    TransshipmentActsFileUploadEvent event,
                    ActionType actionType,
                    Predicate<ProcessedAct> filter) {

                return event.getProcessedActs()
                        .getOrDefault(actionType, Collections.emptyList())
                        .stream()
                        .filter(filter)
                        .sorted(Comparator.comparing(ProcessedAct::getDate, nullsLast(reverseOrder()))
                                .thenComparing(ProcessedAct::getNumber, nullsLast(reverseOrder())))
                        .collect(Collectors.toList());
            }

            private boolean isCreated(ProcessedAct act) {
                return !isError(act) && act.getAction() == Action.CREATE;
            }

            private boolean isUpdated(ProcessedAct act) {
                return !isError(act) && act.getAction() == Action.UPDATE;
            }

            private boolean isError(ProcessedAct act) {
                return Boolean.TRUE.equals(act.getImportFailed());
            }
        };
    }
}
