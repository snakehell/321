package com.icicall.lukoil.superproject.common.web.transportationorders.placements;

import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import lombok.Value;

import java.util.List;
import java.util.Map;

@Value
public class TransportationOrderPlacementResult {
    /**
     * Сформированная DTO Заказа.
     * Используется в разрезе Единичного Заказа.
     */
    TransportationOrderDto transportationOrder;

    /**
     * Представление excel файла.
     */
    UploadDocumentDto transportationOrderUploadDocument;

    /**
     * Найденные коды из Соответствия кодировок справочников.
     */
    Map<ExternalEncodingDictionaryDocumentType, Map<String, List<ExternalEncodingDictionaryDto>>> matches;
}
