package com.icicall.lukoil.superproject.web.transportationorders.orderplacements;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.UnloadType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedFormBuilder;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedFormHolder;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.faces.view.ViewScoped;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderPlacementService {
    final PlanBatchService planBatchService;
    final TransportationOrderService transportationOrderService;
    final ResourceBundle transportationOrderPlacementBundle;

    @Transactional
    public TransportationOrderPrintedForm buildPrintedForm(List<PlanBatchDto> planBatches,
                                                           UnloadType unloadType) {
        var holders = buildHoldersFromPlanBatches(planBatches, unloadType);

        var transportationOrderPrintedFormBuilder =
                new TransportationOrderPrintedFormBuilder(holders, transportationOrderPlacementBundle);
        var printedForm = transportationOrderPrintedFormBuilder.generatePrintedForm();

        saveBuiltTransportationOrders(holders);

        return printedForm;
    }

    private List<TransportationOrderPrintedFormHolder> buildHoldersFromPlanBatches(List<PlanBatchDto> planBatches,
                                                                                   UnloadType unloadType) {
        var holders = planBatches.stream()
                .map(pb -> TransportationOrderPrintedFormHolder.of(
                        pb,
                        planBatchService.getLastLinkedTransportationOrder(pb.getId()))
                )
                .collect(Collectors.toList());

        holders.forEach(holder -> {
            var builtTransportationOrder = buildTransportationOrder(holder.getPlanBatch());
            builtTransportationOrder.setUnloadType(unloadType);
            holder.setTransportationOrder(builtTransportationOrder);
        });

        return holders;
    }

    private void saveBuiltTransportationOrders(List<TransportationOrderPrintedFormHolder> holders) {
        holders.forEach(holder -> transportationOrderService.save(holder.getTransportationOrder()));
    }

    private TransportationOrderDto buildTransportationOrder(PlanBatchDto planBatch) {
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
