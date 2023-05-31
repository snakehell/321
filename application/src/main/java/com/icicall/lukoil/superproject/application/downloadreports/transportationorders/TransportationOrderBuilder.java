package com.icicall.lukoil.superproject.application.downloadreports.transportationorders;

import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderBuilder {
    final TransportationOrderService transportationOrderService;

    public TransportationOrderDto buildTransportationOrder(PlanBatchDto planBatch) {
        TransportationOrderDto transportationOrder = planBatch.getTransportationOrder();

        if (transportationOrder != null) {
            transportationOrder.setId(UUID.randomUUID());
            transportationOrder.setQuantity(planBatch.getAmount().getValue());
            transportationOrder.setChangeNumber(transportationOrder.getChangeNumber() + 1);
            transportationOrder.setPlanBatch(planBatch);

            return transportationOrder;
        }

        int serialNumber =
                transportationOrderService.getNextSerialNumber(planBatch.getTransportationContract().getId());
        String generatedNumber = generateNumber(planBatch, serialNumber);

        var newTransportationOrder = TransportationOrderDto.builder()
                .id(UUID.randomUUID())
                .consignor(planBatch.getConsignor())
                .transportationContract(planBatch.getTransportationContract())
                .material(planBatch.getMaterial())
                .quantity(planBatch.getAmount().getValue())
                .headLossCalculated(planBatch.isHeadLossCalculated())
                .producer(planBatch.getProducer())
                .departurePoint(planBatch.getDeparturePoint())
                .destinationPoint(planBatch.getDestinationPoint())
                .consignee(planBatch.getConsignee())
                .tariffPayer(planBatch.getTransportationTariffPayer())
                .market(planBatch.getMarket())
                .exporter(planBatch.getExporter())
                .ccd(planBatch.getGoodsDeclaration())
                .portPositionNumber(planBatch.getPortPositionNumber())
                .shippingDateSince(planBatch.getShippingDateSince())
                .shippingDateTill(planBatch.getShippingDateTill())
                .creationDate(LocalDate.now())
                .number(generatedNumber)
                .serialNumber(serialNumber)
                .changeNumber(0)
                .planBatch(planBatch)
                .build();

        planBatch.setTransportationOrder(newTransportationOrder);

        return newTransportationOrder;
    }

    private String generateNumber(PlanBatchDto planBatch, int serialNumber) {
        String cargoType = planBatch.getCargoType() == CargoType.OIL
                ? "Н"
                : "НП";
        String registryNumber = planBatch.getTransportationContract().getRegistryNumber();

        String removedLetterPrefix = registryNumber.replaceAll(cargoType, "");
        String removedLeadingZeroes = removedLetterPrefix.replaceAll("^0+", "");

        return String.format("%s%s-%05d", cargoType, removedLeadingZeroes, serialNumber);
    }
}
