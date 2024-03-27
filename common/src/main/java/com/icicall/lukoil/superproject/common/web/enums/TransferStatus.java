package com.icicall.lukoil.superproject.common.web.enums;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.List;

/**
 * Статус передачи документов в ИСУ ЛУКОЙЛ.
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum TransferStatus {
    /**
     * Не подготовлена к отправке.
     */
    UNAVAILABLE(""),
    /**
     * Актуальная версия требует отправки.
     */
    ACTUAL_VERSION_NOT_SENT("grey-text"),
    /**
     * Передан успешно в SAP, ответ об обработке еще не получен.
     */
    SENT("yellow-text"),
    /**
     * Пришел ответ о возникшей ошибке при обработке.
     */
    ERROR("red-text"),
    /**
     * Пришел ответ об успешной обработке.
     */
    SUCCESS("green-text");

    @Getter
    String styleClass;

    private static final List<TransferStatus> EXPORTABLE_TRANSFER_STATUSES = List.of(ACTUAL_VERSION_NOT_SENT, ERROR);

    public static List<TransferStatus> getActualTransferStatuses() {
        return List.of(ACTUAL_VERSION_NOT_SENT, SENT, ERROR, SUCCESS);
    }

    //TODO: add data flow dependent
    public static List<TransferStatus> getExportableTransferStatuses() {
        return EXPORTABLE_TRANSFER_STATUSES;
    }
}
