package com.icicall.lukoil.superproject.web.downloadreports.transportationorders;

import com.icicall.ideal.idealfaces.el.Functions;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.countries.CountryDto;
import com.icicall.lukoil.superproject.common.web.enums.CompoundType;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderType;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.AttorneyPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.TransportationOrderPrintedFormHeaderInfo;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.TransportationOrderPrintedFormItem;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.emptyStringIfNull;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.web.utils.FormatUtils.formatDecimalValue;
import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;

@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderPrintedFormBuilder {
    List<TransportationOrderPrintedFormHolder> holders;
    ResourceBundle transportationOrderPlacementBundle;

    public TransportationOrderPrintedForm generatePrintedForm() {
        var builder = TransportationOrderPrintedForm.builder();

        var holder = extractAny();
        var transportationOrder = holder.getTransportationOrder();

        builder.headerInfo(buildHeaderInfo(holder));

        if (transportationOrder.getTransportationOrderType() == TransportationOrderType.SINGLE) {
            builder.item(buildItem(holder));
        } else {
            builder.items(buildItems(holders));
        }

        builder.creation(isCreation(transportationOrder));
        builder.single(isSingle(transportationOrder));
        builder.cargoType(transportationOrder.getPlanBatch().getCargoType());
        builder.attorney(buildAttorney());

        buildExecutive(builder, transportationOrder.getExecutive());

        return builder.build();
    }

    private TransportationOrderPrintedFormHeaderInfo buildHeaderInfo(TransportationOrderPrintedFormHolder holder) {
        var transportationOrder = holder.getTransportationOrder();

        CargoType cargoType = transportationOrder.getPlanBatch().getCargoType();

        return TransportationOrderPrintedFormHeaderInfo.builder()
                .planBatchNumber(transportationOrder.getPlanBatch().getId().toString())
                .shippingPeriod(buildShippingPeriod(transportationOrder.getShippingPeriod()))
                .consignor(transportationOrder.getConsignor().getName())
                .cargoType(buildCargoType(cargoType))
                .tariffPayer(transportationOrder.getTariffPayer().getName())
                .headLossCalculated(transportationOrder.isHeadLossCalculated())
                .currentDate(DateUtils.getDateFormatter().format(LocalDate.now()))
                .outgoingNumberFull(buildOutgoingNumberFull(cargoType,
                        transportationOrder.getOutgoingNumber(), transportationOrder.getOutgoingNumberDate()))
                .build();
    }

    private String buildShippingPeriod(YearMonth shippingPeriod) {
        if (shippingPeriod == null) {
            return "";
        }

        return shippingPeriod.format(DateTimeFormatter.ofPattern("LLLL yyyy", new Locale("ru")));
    }

    private String buildCargoType(CargoType cargoType) {
        return Functions.getEnumDescriptionFromBundle(transportationOrderPlacementBundle, cargoType).toLowerCase();
    }

    private String buildOutgoingNumberFull(CargoType cargoType, Integer outgoingNumber, LocalDate outgoingNumberDate) {
        if (outgoingNumber == null && outgoingNumberDate == null) {
            return "";
        }

        String cargoTypeShort = cargoType == CargoType.OIL
                ? transportationOrderPlacementBundle.getString("oilShort")
                : transportationOrderPlacementBundle.getString("oilProductShort");

        return String.format("%s-%s-%s",
                cargoTypeShort,
                DateUtils.getDateFormatter(DatePattern.MM).format(outgoingNumberDate),
                outgoingNumber);
    }

    private TransportationOrderPrintedFormItem buildItem(TransportationOrderPrintedFormHolder holder) {
        var transportationOrder = holder.getTransportationOrder();

        BigDecimal materialQuantityBefore = BigDecimal.ZERO;
        if (holder.getMaterialQuantityBefore() != null) {
            materialQuantityBefore = holder.getMaterialQuantityBefore();
        }

        return TransportationOrderPrintedFormItem.builder()
                .consignor(transportationOrder.getConsignor().getName())
                .salesOrder(transportationOrder.getNumber())
                .changeNumber(transportationOrder.getChangeNumber())
                .contractNumber(transportationOrder.getTransportationContract().getRegistryNumber())
                .material(transportationOrder.getMaterial().getName())
                .materialQuantity(transportationOrder.getQuantity())
                .materialQuantityFormatted(formatDecimalValue("#,###.###", ',', transportationOrder.getQuantity()))
                .materialQuantityBefore(materialQuantityBefore)
                .producer(transportationOrder.getProducer().getName())
                .departurePoint(transportationOrder.getDeparturePoint().getName())
                // На текущий момент выводим данные по Району сбыта в поле Пункт назначения
                .destinationPoint(emptyStringIfNull(transportationOrder.getSalesPlace(), SalesPlaceDto::getName))
                .destinationCountry(emptyStringIfNull(transportationOrder.getDestinationCountry(), CountryDto::getName))
                .consignee(transportationOrder.getConsignee().getName())
                .tariffPayer(transportationOrder.getTariffPayer().getName())
                .headLossCalculated(transportationOrder.isHeadLossCalculated())
                .market(buildMarket(transportationOrder.getMarket()))
                .ccd(transportationOrder.getCcd())
                .ccdRecipient(transportationOrder.getCcdRecipient())
                .exporter(extractField(transportationOrder.getExporter(), CounterpartyDto::getName))
                .portPositionNumber(transportationOrder.getPortPositionNumber())
                .shippingDateSince(emptyStringIfNull(
                        transportationOrder.getShippingDateSince(), date -> DateUtils.getDateFormatter().format(date)))
                .shippingDateTill(emptyStringIfNull(
                        transportationOrder.getShippingDateTill(), date -> DateUtils.getDateFormatter().format(date)))
                .export(transportationOrder.getMarket() == Market.EXPORT)
                .sea(isSea(transportationOrder.getPlanBatch()))
                .notes(transportationOrder.getNotes())
                .conditions(buildConditions(transportationOrder.getCompoundType()))
                .build();
    }

    private List<TransportationOrderPrintedFormItem> buildItems(List<TransportationOrderPrintedFormHolder> holders) {
        return holders.stream()
                .map(this::buildItem)
                .sorted(comparing(TransportationOrderPrintedFormItem::getMaterial, naturalOrder()))
                .collect(Collectors.toList());
    }

    private String buildMarket(Market market) {
        return Functions.getEnumDescriptionFromBundle(transportationOrderPlacementBundle, market);
    }

    private String buildConditions(CompoundType compoundType) {
        if (compoundType == null) {
            return null;
        }

        return Functions.getEnumDescriptionFromBundle(transportationOrderPlacementBundle, compoundType);
    }

    private boolean isCreation(TransportationOrderDto transportationOrder) {
        return transportationOrder.getChangeNumber() == 0;
    }

    private boolean isSingle(TransportationOrderDto transportationOrder) {
        return transportationOrder.getTransportationOrderType().equals(TransportationOrderType.SINGLE);
    }

    private boolean isSea(PlanBatchDto planBatch) {
        return planBatch.getShipmentCondition().isSea();
    }

    private void buildExecutive(TransportationOrderPrintedForm.TransportationOrderPrintedFormBuilder builder,
                                String executiveInfo) {
        final String phoneNumberRegexp = "((\\+7)|(\\d+)|(\\(?(495|499)\\)?))";
        Matcher phoneMatcher = Pattern.compile(phoneNumberRegexp)
                .matcher(executiveInfo);

        if (phoneMatcher.find()) {
            builder.executive(executiveInfo.substring(0, phoneMatcher.start() - 1));
            builder.executiveContacts(executiveInfo.substring(phoneMatcher.start()));
        } else {
            builder.executive(executiveInfo);
        }
    }

    //TODO на текущий момент хардкодим доверенность из шаблона
    // в дальнейшем информация будет тянуться из справочника подписантов с доверенностями
    private AttorneyPrintedForm buildAttorney() {
        return TransportationOrderPrintedForm.AttorneyPrintedForm.builder().build();
    }

    /**
     * Возвращает первый элемент коллекции (Элемент гарантированно будет существовать в коллекции).
     * Для билда печатной формы нам не важно, какой это именно объект, если в листе их более 1.
     * Поскольку у всех объектов множественной выгрузки всегда одинаковые поля в хедере печатной формы:
     * Тип груза, Грузоотправитель, Плательщик тарифа, Расчет потерь.
     */
    private TransportationOrderPrintedFormHolder extractAny() {
        return this.holders.stream()
                .findAny()
                .orElseThrow(() -> new RuntimeException("No data for the order placement"));
    }
}
