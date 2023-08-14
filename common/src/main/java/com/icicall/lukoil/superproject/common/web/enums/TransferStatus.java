package com.icicall.lukoil.superproject.common.web.enums;

import com.icicall.lukoil.superproject.common.web.requests.RequestStatus;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Статус передачи документов в ИСУ ЛУКОЙЛ.
 */
public enum TransferStatus {
    SENT,
    ERROR,
    RESPONSE_RECEIVED;

    public static List<String> getErrorStatuses() {
        return Stream.of(RequestStatus.ERROR, RequestStatus.FAILED_TRANSFER)
                .map(Enum::name)
                .collect(Collectors.toList());
    }
}
