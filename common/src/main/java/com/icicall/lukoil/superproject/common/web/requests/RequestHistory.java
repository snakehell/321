package com.icicall.lukoil.superproject.common.web.requests;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

@Value
@Builder
public class RequestHistory implements Comparable<RequestHistory> {
    UUID messageId;
    Type type;
    LocalDateTime timestamp;
    String username;
    String systemReceiver;

    LocalDateTime entityIntegrationVersion;

    LocalDateTime responseTimestamp;
    RequestStatus status;
    String externalCode;
    String messages;

    @Override
    public int compareTo(RequestHistory o) {
        int comparing =
                Objects.compare(entityIntegrationVersion, o.getEntityIntegrationVersion(), nullsLast(naturalOrder()));

        if (comparing == 0) {
            comparing = Objects.compare(timestamp, o.getTimestamp(), nullsLast(naturalOrder()));
        }
        if (comparing == 0) {
            comparing =  Objects.compare(messageId, o.getMessageId(), nullsLast(naturalOrder()));
        }
        if (comparing == 0) {
            comparing = Objects.compare(responseTimestamp, o.getResponseTimestamp(), nullsLast(naturalOrder()));
        }
        return comparing;
    }
}
