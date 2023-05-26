package com.icicall.lukoil.superproject.web.downloadreports.transportationorders;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.EmpowermentPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.TransportationOrderPrintedFormHeaderInfo;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.TransportationOrderPrintedFormItem;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderPrintedFormBuilder {
    List<TransportationOrderPrintedFormHolder> holders;

    public TransportationOrderPrintedForm generatePrintedForm() {
        var items = holders.stream()
                .map(this::buildItem)
                .collect(Collectors.toList());

        return TransportationOrderPrintedForm.builder()
                .headerInfo(buildHeaderInfo())
                .item(buildItem(extractSingle()))
                .items(items)
                .isCreation(isCreation())
                .empowerment(buildEmpowerment())
                .build();
    }

    private TransportationOrderPrintedFormHeaderInfo buildHeaderInfo() {
        var holder = extractSingle();
        var transportationOrder = holder.getTransportationOrder();

        return TransportationOrderPrintedFormHeaderInfo.builder()
                .currentYearMonth(buildCurrentYearMonth())
                .consignor(transportationOrder.getConsignor().getName())
                .cargoType(buildCargoType(holder.getCargoType()))
                .tariffPayer(transportationOrder.getTariffPayer().getName())
                .headLossCalculated(transportationOrder.isHeadLossCalculated())
                .build();
    }

    private TransportationOrderPrintedFormItem buildItem(TransportationOrderPrintedFormHolder holder) {
        var transportationOrder = holder.getTransportationOrder();

        BigDecimal materialQuantityBefore = BigDecimal.ZERO;
        if (holder.getMaterialQuantityBefore() != null) {
            materialQuantityBefore = holder.getMaterialQuantityBefore();
        }

        BigDecimal materialQuantityDifference = transportationOrder.getQuantity().subtract(materialQuantityBefore);

        return TransportationOrderPrintedFormItem.builder()
                .consignor(transportationOrder.getConsignor().getName())
                .salesOrder(transportationOrder.getNumber())
                .changeNumber(transportationOrder.getChangeNumber())
                .contractNumber(transportationOrder.getTransportationContract().getRegistryNumber())
                .material(transportationOrder.getMaterial().getName())
                .materialQuantity(transportationOrder.getQuantity())
                .materialQuantityBefore(materialQuantityBefore)
                .materialQuantityDifference(materialQuantityDifference)
                .producer(transportationOrder.getProducer().getName())
                .departurePoint(transportationOrder.getDeparturePoint().getName())
                .destinationPoint(transportationOrder.getDestinationPoint().getName())
                .consignee(transportationOrder.getConsignee().getName())
                .tariffPayer(transportationOrder.getTariffPayer().getName())
                .headLossCalculated(transportationOrder.isHeadLossCalculated())
                .market(buildMarket(transportationOrder.getMarket()))
                .exporter(transportationOrder.getExporter().getName())
                .isExport(transportationOrder.getMarket() == Market.EXPORT)
                .build();
    }

    private String buildMarket(Market market) {
        return market == Market.INTERNAL
                ? "Внутренние поставки"
                : "Экспорт";
    }

    private String buildCurrentYearMonth() {
        Calendar calendar = Calendar.getInstance();

        return new SimpleDateFormat("LLLL yyyy", new Locale("ru")).format(calendar.getTime());
    }

    private String buildCargoType(CargoType cargoType) {
        return cargoType == CargoType.OIL
                ? "нефти"
                : cargoType == CargoType.OIL_PRODUCT
                ? "нефтепродуктов"
                : "";
    }

    private boolean isCreation() {
        return extractSingle().getTransportationOrder().getChangeNumber() == 0;
    }

    //TODO на текущий момент хардкодим доверенность из шаблона
    // в дальнейшем информация будет тянуться из справочника подписантов с доверенностями
    private EmpowermentPrintedForm buildEmpowerment() {
        return TransportationOrderPrintedForm.EmpowermentPrintedForm.builder().build();
    }

    /**
     * Возвращает первый элемент коллекции (Элемент гарантированно будет существовать в коллекции).
     */
    private TransportationOrderPrintedFormHolder extractSingle() {
        return this.holders.get(0);
    }
}
