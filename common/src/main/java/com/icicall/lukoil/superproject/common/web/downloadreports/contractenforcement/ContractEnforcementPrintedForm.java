package com.icicall.lukoil.superproject.common.web.downloadreports.contractenforcement;

import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertMonthToVerbal;

/**
 * Excel отчет из РМ "Исполнение контрактов".
 */
@Value
@Builder
public class ContractEnforcementPrintedForm {

    /**
     * Ответственное лицо в отчете с полномочием "Ответственное лицо в отчете "Исполнение контрактов"".
     */
    ResponsiblePersonDto responsiblePerson;

    /**
     * Период, по которому формируется отчет.
     */
    YearMonth period;

    /**
     * Наименование организации-респондента (действующее на конец периода формирования отчета).
     */
    String respondentName;

    /**
     * Информация о фактически исполненных контрактах, в том числе в разрезе условий поставок.
     */
    List<ContractInfo> contracts;

    /**
     * Количество товаров, поставленных в рамках контрактов, по видам транспорта.
     */
    List<TransportTypeInfo> transportTypes;

    /**
     * Количество товаров, поставленных в разрезе стран назначения и покупателей товаров, с точностью до сотых.
     */
    List<CountryCustomerCompliance> countryCustomerCompliance;

    /**
     * Информация о товарах, поставленных в рамках контрактов и убывших с территории Российской федерации морским
     * транспортом, в разрезе портов Российской федерации с указанием затрат на страхование
     * и стоимости фрахта до соответствующих стран выгрузки товаров.
     */
    List<PortCountryCompliance> portCountryCompliance;

    public String getMonth() {
        return convertMonthToVerbal(period.getMonth());
    }

    public boolean isEmpty() {
        return contracts.isEmpty() && transportTypes.isEmpty()
                && countryCustomerCompliance.isEmpty() && portCountryCompliance.isEmpty();
    }

    /**
     * Метод возвращает количество строк в отчете.
     * Используется для корректного определения области печати.
     */
    public int getRowsCount() {
        return 60 + contracts.size() + transportTypes.size()
                + countryCustomerCompliance.size() + portCountryCompliance.size();
    }

    /**
     * Метод возвращает количество столбцов в отчете.
     * Используется для корректного определения области печати.
     */
    public int getColumnsCount() {
        return 6;
    }

    @Value
    @Builder
    public static class ContractInfo {

        /**
         * Название условия поставки.
         */
        String supplyConditionName;

        /**
         * Количество уникальных значений номеров контрактов сбытовых/агентских, указанных в плановых партиях.
         */
        Integer shipmentsCount;

        /**
         * Сумма "Масса нетто, т" в тысячах тонн не удаленных позиций, в Инкотермс 1 плановых партий которых
         * указано соответствующее условие поставки, с двумя знаками после запятой.
         */
        BigDecimal mass;

        /**
         * Количество уникальных пересечений контрактов для каждого базиса поставки с отличными базисами.
         */
        List<DescriptionGroup> descriptionGroups;

        public String getDescription() {
            ResourceBundle printedFormBundle = ResourceBundle.getBundle(
                    "com.icicall.lukoil.superproject.common.ContractEnforcementPrintedForm");
            String descriptionPattern = printedFormBundle.getString("descriptionPattern");

            return descriptionGroups.stream()
                    .filter(Objects::nonNull)
                    .map(pair -> {
                        int contractsCount = pair.getContractsCount();
                        Set<String> group = pair.getGroup();
                        String formattedGroup = String.join(", ", group);
                        int groupSize = group.size();
                        return String.format(descriptionPattern, contractsCount, formattedGroup, groupSize);
                    })
                    .collect(Collectors.joining(", "));
        }

        @Value
        public static class DescriptionGroup {

            /**
             * Количество общих контрактов.
             */
            Integer contractsCount;

            /**
             * Перечисление названий условий поставки, пересекающихся по общим контрактам.
             */
            Set<String> group;
        }
    }

    @Value
    @Builder
    public static class TransportTypeInfo {

        /**
         * Описание Минэнерго вида транспорта.
         */
        String transportType;

        /**
         * Внешний код Минэнерго вида транспорта.
         */
        String externalCode;

        /**
         *  Сумма "Масса нетто, т" в тысячах тонн не удаленных позиций документов продажи, условию отгрузки которых
         *  соответствует указанный Внешний код Минэнерго, с двумя знаками после запятой.
         */
        BigDecimal massBefore;

        /**
         * Сумма "Масса нетто, т" в тысячах тонн не удаленных позиций сторонних актов и документов продажи
         * с типом операции "отгрузка/Dispatch", условию отгрузки которых соответствует указанный Внешний код Минэнерго,
         * с двумя знаками после запятой.
         */
        BigDecimal massAfter;
    }

    @Value
    @Builder
    public static class CountryCustomerCompliance {

        /**
         * Название страны.
         */
        String countryName;

        /**
         * Трехбуквенный код страны назначения.
         */
        String countryCode;

        /**
         *  Английское название покупателя (действующее на конец периода формирования отчета).
         */
        String customerName;

        /**
         * Сумма "Масса нетто, т" сгруппированных по стране и покупателю не удаленных позиций документов продажи
         * в тысячах тонн с двумя знаками после запятой.
         */
        BigDecimal mass;
    }

    @Value
    @Builder
    public static class PortCountryCompliance {

        /**
         * Описание Минэнерго узла операции актов.
         */
        String portName;

        /**
         * Внешний код Минэнерго узла операции актов.
         */
        String portCode;

        /**
         * Название страны назначения.
         */
        String countryName;

        /**
         * Трехбуквенный код страны назначения.
         */
        String countryCode;

        /**
         * Сумма "Масса нетто, т" сгруппированных позиций в тысячах тонн с двумя знаками после запятой.
         */
        BigDecimal mass;
    }
}
