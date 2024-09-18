package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.transshipmentacts.ProcessedAct;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;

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
    EnumMap<ActionType, List<ProcessedAct>> processedActs;

    /**
     * Ошибки, которые возникли до возможности обработки актов.
     */
    List<UploadResult.Message> errors;
}
