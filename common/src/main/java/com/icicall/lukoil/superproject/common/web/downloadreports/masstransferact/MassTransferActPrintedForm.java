package com.icicall.lukoil.superproject.common.web.downloadreports.masstransferact;

import com.icicall.lukoil.superproject.common.web.enums.TransneftParticipation;
import lombok.Builder;
import lombok.Value;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Excel отчет из РМ "Акт перевода масс".
 */
@Value
@Builder
public class MassTransferActPrintedForm {
    /**
     * Последняя дата месяца формирования документа.
     */
    Date lastMonthDay;

    /**
     * Месяц формирования отчета в предложном падеже.
     */
    String prepositionalCaseMonth;

    /**
     * Производитель.
     */
    String producer;

    /**
     * Договоры комиссии/закупки.
     */
    String purchaseContracts;

    /**
     * Участие ПАО "Транснефть".
     */
    TransneftParticipation transneftParticipation;

    /**
     * Пользователь, формирующий отчет.
     */
    String author;

    /**
     * Номер телефона пользователя.
     */
    String phoneNumber;

    /**
     * Позиции отчета.
     * Одна позиция соответствует одному покупателю.
     */
    @Builder.Default
    List<MassTransferActPositionPrintedForm> positions = new ArrayList<>();
}
