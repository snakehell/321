package com.icicall.lukoil.superproject.integration.transportationorders.paymentassignments;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Тексты листов задания на платеж (СУПер).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDocumentDto {
    /**
     * Порядковый номер листа задания на платеж.
     */
    String documentPostfix;

    /**
     * Текст листа задания на платеж.
     */
    String text;
}
