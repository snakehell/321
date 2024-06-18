package com.icicall.lukoil.superproject.web.dictionaries.tankers;

import com.icicall.ideal.portal.spring.core.mailingnotifications.events.MailingNotificationEvent;
import com.icicall.ideal.portal.spring.core.mailingnotifications.processors.MailingNotificationProcessor;
import com.icicall.lukoil.superproject.application.tankers.TankerUpdatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class TankerEventListener {
    private final MailingNotificationProcessor defaultMailingNotificationProcessor;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void processTankerUpdatedEvent(TankerUpdatedEvent event) {
        defaultMailingNotificationProcessor.process(buildEvent(event));
    }

    private MailingNotificationEvent buildEvent(TankerUpdatedEvent event) {
        return new MailingNotificationEvent() {
            @Override
            public String getNotifyType() {
                return event.getNotifyType();
            }

            @Override
            public Map<String, Object> getFtlParameters() {
                Map<String, Object> parameters = new HashMap<>();

                parameters.put("updateDateTime", event.getUpdateDateTime());
                parameters.put("userFullName", event.getUserFullName());
                parameters.put("tankerName", event.getTankerName());
                parameters.put("id", event.getTankerId());
                parameters.put("imo", event.getImo());
                parameters.put("mmsi", event.getMmsi());

                return parameters;
            }
        };
    }
}
