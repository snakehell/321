package com.icicall.lukoil.superproject.web.transshipmentacts.processing;

import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Value
@Builder
public class TransshipmentActsFileUploadEvent {

    /**
     * Дата и время загрузки.
     */
    LocalDateTime uploadDateTime;

    /**
     * ФИО загрузившего файл.
     */
    String fullName;

    /**
     * Имя файла.
     */
    String fileName;

    /**
     * Соответствие обработанных актов с их типами.
     */
    Map<ActionType, List<TransshipmentActDataProcessingManager.ProcessedAct>> processedActs;
}
