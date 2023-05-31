package com.icicall.lukoil.superproject.web.downloadreports.transportationorders;

import com.icicall.ideal.idealfaces.el.Functions;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.AttorneyPrintedForm;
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
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;

@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderPrintedFormBuilder {
    List<TransportationOrderPrintedFormHolder> holders;
    ResourceBundle transportationOrderPlacementBundle;

    public TransportationOrderPrintedForm generatePrintedForm() {
        var items = holders.stream()
                .map(this::buildItem)
                .sorted(comparing(TransportationOrderPrintedFormItem::getMaterial, naturalOrder()))
                .collect(Collectors.toList());

        return TransportationOrderPrintedForm.builder()
                .headerInfo(buildHeaderInfo())
                .item(buildItem(extractSingle()))
                .items(items)
                .isCreation(isCreation())
                .attorney(buildAttorney())
                .build();
    }

    private TransportationOrderPrintedFormHeaderInfo buildHeaderInfo() {
        var holder = extractSingle();
        var transportationOrder = holder.getTransportationOrder();
        var planBatch = holder.getPlanBatch();

        return TransportationOrderPrintedFormHeaderInfo.builder()
                .currentYearMonth(buildCurrentYearMonth())
                .consignor(transportationOrder.getConsignor().getName())
                .cargoType(buildCargoType(planBatch.getCargoType()))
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

        var exporter = transportationOrder.getExporter() != null
                ? transportationOrder.getExporter().getName()
                : "";

        var ccd = transportationOrder.getCcd() != null
                ? transportationOrder.getCcd()
                : "";

        var portPositionNumber = transportationOrder.getPortPositionNumber() != null
                ? transportationOrder.getPortPositionNumber()
                : "";

        var shippingDateSince = transportationOrder.getShippingDateSince() != null
                ? TransportationOrderPrintedForm.dateFormatter.format(transportationOrder.getShippingDateSince())
                : "";

        var shippingDateTill = transportationOrder.getShippingDateTill() != null
                ? TransportationOrderPrintedForm.dateFormatter.format(transportationOrder.getShippingDateTill())
                : "";

        return TransportationOrderPrintedFormItem.builder()
                .consignor(transportationOrder.getConsignor().getName())
                .salesOrder(transportationOrder.getNumber())
                .changeNumber(transportationOrder.getChangeNumber())
                .contractNumber(transportationOrder.getTransportationContract().getRegistryNumber())
                .material(transportationOrder.getMaterial().getName())
                .materialQuantity(transportationOrder.getQuantity())
                .materialQuantityBefore(materialQuantityBefore)
                .producer(transportationOrder.getProducer().getName())
                .departurePoint(transportationOrder.getDeparturePoint().getName())
                .destinationPoint(transportationOrder.getDestinationPoint().getName())
                .consignee(transportationOrder.getConsignee().getName())
                .tariffPayer(transportationOrder.getTariffPayer().getName())
                .headLossCalculated(transportationOrder.isHeadLossCalculated())
                .market(buildMarket(transportationOrder.getMarket()))
                .ccd(ccd)
                .portPositionNumber(portPositionNumber)
                .shippingDateSince(shippingDateSince)
                .shippingDateTill(shippingDateTill)
                .exporter(exporter)
                .isExport(transportationOrder.getMarket() == Market.EXPORT)
                .build();
    }

    private String buildMarket(Market market) {
        return Functions.getEnumDescriptionFromBundle(transportationOrderPlacementBundle, market);
    }

    private String buildCurrentYearMonth() {
        return new SimpleDateFormat("LLLL yyyy", new Locale("ru")).format(Calendar.getInstance().getTime());
    }

    private String buildCargoType(CargoType cargoType) {
        return Functions.getEnumDescriptionFromBundle(transportationOrderPlacementBundle, cargoType).toLowerCase();
    }

    private boolean isCreation() {
        return extractSingle().getTransportationOrder().getChangeNumber() == 0;
    }

    //TODO на текущий момент хардкодим доверенность из шаблона
    // в дальнейшем информация будет тянуться из справочника подписантов с доверенностями
    private AttorneyPrintedForm buildAttorney() {
        return TransportationOrderPrintedForm.AttorneyPrintedForm.builder().build();
    }

    /**
     * Возвращает первый элемент коллекции (Элемент гарантированно будет существовать в коллекции).
     */
    private TransportationOrderPrintedFormHolder extractSingle() {
        return this.holders.get(0);
    }
}
