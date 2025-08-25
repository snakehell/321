package com.icicall.lukoil.superproject.common.web.transportationorders.placements;

import com.icicall.lukoil.superproject.common.externalencoding.ExternalDescriptionsMatchingHelper;
import com.icicall.lukoil.superproject.common.plannedorders.PlannedOrderContent;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderPrintedForm;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.multiple.PlanBatchOrderPlacementDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Контекст процесса размещения Заказов.
 */
@Data
@Builder(toBuilder = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransportationOrderPlacementContext {
    /**
     * Общая конфигурация.
     */
    TransportationOrderPlacementConfig placementConfig;

    /**
     * ПП на основе которой размещается Заказ.
     * Используется в разрезе Единичного Заказа.
     */
    PlanBatchDto planBatch;
    /**
     * Сформированная DTO Заказа.
     * Используется в разрезе Единичного Заказа.
     */
    TransportationOrderDto transportationOrder;
    /**
     * Для операции OVERWRITE - представляет выбранную версию Заказа в редакторе ПП.
     * Для формирования PREVIEW Заказа - представляет собой найденную предыдущую версию Заказа.
     * Используется в разрезе Единичного Заказа.
     */
    TransportationOrderDto transportationOrderLastVersion;

    /**
     * ПП на основе которых размещаются Заказы.
     * Используется в разрезе Множественного Заказа.
     */
    List<PlanBatchDto> planBatches;
    /**
     * Сформированные DTO Заказов.
     * Используется в разрезе Множественного Заказа.
     */
    List<TransportationOrderDto> transportationOrders;
    /**
     * Выбранные ПП в попапе Множественного Заказа.
     * Используется в разрезе Множественного Заказа.
     */
    List<PlanBatchOrderPlacementDto> selectedPlanBatches;

    /**
     * Список танкерных номинаций из редактора ПП.
     */
    List<TankerloadPositionDto> tankerloadPositions;

    /**
     * Вспомогательный класс для получения значения из соответствий кодировок справочников.
     */
    ExternalDescriptionsMatchingHelper externalDescriptionsMatchingHelper;

    /**
     * Найденные коды из Соответствия кодировок справочников.
     */
    Map<ExternalEncodingDictionaryDocumentType, Map<String, List<ExternalEncodingDictionaryDto>>> matches;

    /**
     * Контекст для формирования печатной формы.
     */
    PrintedFormContext printedFormContext;
    /**
     * Печатная форма Заказа.
     */
    TransportationOrderPrintedForm printedForm;

    /**
     * Наименование выгружаемого excel файла.
     */
    String fileName;
    /**
     * Контент выгруженного excel файла.
     */
    byte[] excelContent;
    /**
     * Представление excel файла.
     */
    UploadDocumentDto transportationOrderUploadDocument;

    /**
     * Плановая заявка.
     */
    PlannedOrderContent plannedOrder;

    @Data
    @Builder
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class PrintedFormContext {
        Map<TransportationOrderDto, BigDecimal> transportationOrderWithPreviousMaterialQuantity;
        TransportationOrderDto transportationOrderWithPreviousChangeNumber;
        TransportationOrderDto transportationOrderWithMaxChangeNumber;
    }
}
