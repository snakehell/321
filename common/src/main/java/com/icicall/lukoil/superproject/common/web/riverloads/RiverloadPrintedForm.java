package com.icicall.lukoil.superproject.common.web.riverloads;

import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToNominativeCase;

/**
 * Группы excel отчета из РМ "Речные номинации".
 */
@Value
@Builder
public class RiverloadPrintedForm {

    /**
     * Плановая партия с.
     */
    YearMonth planBatchSince;

    /**
     * Порт.
     */
    String port;

    /**
     * Причал.
     */
    String berth;

    /**
     * Список строк с данными номинаций.
     */
    @Builder.Default
    List<RiverloadPrintedFormItem> items = new ArrayList<>();

    public String getDate() {
        return StringUtils.capitalize(convertToNominativeCase(planBatchSince));
    }

    /**
     * Строка с данными номинации.
     */
    @Value
    @Builder
    public static class RiverloadPrintedFormItem {

        /**
         * Танкер.
         */
        TankerDto tanker;

        /**
         * Дата подхода.
         */
        Date approachDate;

        /**
         * Дата погрузки.
         */
        Date shippingDate;

        /**
         * Примечание.
         */
        String comment;

        /**
         * Статус веттинг инспекции.
         */
        VettingInspectionStatus vettingInspectionStatus;

        /**
         * Признак удаления.
         */
        boolean deleted;

        /**
         * Список позиций номинации.
         */
        @Builder.Default
        List<RiverloadPrintedFormPosition> positions = new ArrayList<>();

        /**
         * Считает Масса нетто к отгрузке для номинации, суммируя Масса нетто груза всех неудаленных позиций.
         * @return Масса нетто к отгрузке, т.
         */
        @SuppressWarnings("unused")
        public BigDecimal getPlannedNetLoadingMass() {
            return positions.stream()
                    .filter(p -> !p.isDeleted())
                    .map(RiverloadPrintedFormPosition::getNetVolume)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }

    /**
     * Данные позиции номинации.
     */
    @Value
    @Builder
    public static class RiverloadPrintedFormPosition {

        /**
         * Наименование груза.
         */
        String materialName;

        /**
         * Масса нетто груза, т.
         */
        BigDecimal netVolume;

        /**
         * Признак удаления.
         */
        boolean deleted;
    }
}
