package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.VolumeWeightRecalculationParamDto;
import lombok.NonNull;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface VolumeWeightRecalcParamFindByAdditionalDocumentQuery {

    /**
     * Метод позволяет найти связанные параметры объемно-массового пересчета для актов слива, отгрузки и перевалки
     * на основе Дополнительного документа.
     *
     * @param excludedActId Исключаемый документ, поскольку текущая логика отрабатывает
     *                      в рамках конкретного документа и он не должен попадать в выборку
     * @param type          Тип дополнительного документа
     * @param number        Номер дополнительного документа
     * @param date          Дата дополнительного документа
     * @return              Коллекцию параметров объемно-массового пересчета.
     */
    List<VolumeWeightRecalculationParamDto> perform(@NonNull UUID excludedActId,
                                                    @NonNull String type,
                                                    @NonNull String number,
                                                    @NonNull LocalDate date);
}
