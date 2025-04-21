package com.icicall.lukoil.superproject.common.mailings.transshipmentacts;

import lombok.Value;

import java.util.List;

/**
 * Хранит фактические данные отклонений.
 */
@Value
public class TransshipmentActDeviationDetailDto {
    List<TransshipmentActDeviationDeviationData> deviationData;
}
