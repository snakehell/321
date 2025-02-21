package com.icicall.lukoil.superproject.common.web.supplychains;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActContent;
import lombok.Builder;
import lombok.Value;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Предыдущий документ в рамках цепочки (акт предыдущего плеча, отгрузка или излишек).
 */
@Value
@Builder
public class PreviousDocumentDto implements Serializable, TransshipmentActContent {
    String number;
    LocalDate date;
}
