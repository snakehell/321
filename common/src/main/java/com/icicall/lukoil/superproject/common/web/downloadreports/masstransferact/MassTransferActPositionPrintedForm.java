package com.icicall.lukoil.superproject.common.web.downloadreports.masstransferact;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Value
@Builder
public class MassTransferActPositionPrintedForm {
    /**
     * Покупатель.
     */
    String buyer;

    /**
     * Одна строка в отчете равна одной позиции коносамента/акта приёма,
     * принадлежащей месяцу фильтра отчета и производителю из фильтра отчета.
     */
    @Builder.Default
    List<PositionItemPrintedForm> items = new ArrayList<>();

    @Value
    @Builder
    public static class PositionItemPrintedForm {
        /**
         * Номер МП.
         */
        String routeTelegramNumber;

        /**
         * Номер ПД.
         */
        String documentNumber;

        /**
         * Номер контракта.
         */
        String contractNumber;

        /**
         * Направление отгрузки.
         */
        String salesPlace;

        /**
         * Дата продажи.
         */
        Date saleDate;

        /**
         * Брутто, т.
         */
        BigDecimal grossMassInTons;

        /**
         * Нетто ASTM, т.
         */
        BigDecimal netMassInTonsAstm;

        /**
         * Нетто ГОСТ, т.
         */
        BigDecimal netMassInTonsGost;

        /**
         * Номер договора.
         */
        String purchaseContractNumber;
    }
}
