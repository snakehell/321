package com.icicall.lukoil.superproject.web.transportationorders.orderplacements;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderType;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedFormBuilder;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedFormHolder;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.faces.view.ViewScoped;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.joining;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderPlacementService {
    final TransportationOrderService transportationOrderService;
    final ResourceBundle transportationOrderPlacementBundle;
    final UserService userService;

    @Transactional
    public TransportationOrderPrintedForm buildPrintedForm(List<PlanBatchDto> planBatches,
                                                           TransportationOrderType transportationOrderType) {
        var holders = buildHoldersFromPlanBatches(planBatches, transportationOrderType);

        var transportationOrderPrintedFormBuilder =
                new TransportationOrderPrintedFormBuilder(holders, transportationOrderPlacementBundle);
        var printedForm = transportationOrderPrintedFormBuilder.generatePrintedForm();

        saveBuiltTransportationOrders(holders);

        return printedForm;
    }

    private List<TransportationOrderPrintedFormHolder> buildHoldersFromPlanBatches(
            List<PlanBatchDto> planBatches,
            TransportationOrderType transportationOrderType) {
        User currentUser = userService.build(Faces.getRemoteUser(), true);

        var holders = planBatches
                .stream()
                .map(this::buildHolder)
                .collect(Collectors.toList());

        holders.forEach(holder -> {
            PlanBatchDto planBatchFromHolder = holder.getPlanBatch();
            planBatchFromHolder.setExecutive(extractExecutiveInfo(currentUser, planBatchFromHolder.getClass()));
            var builtTransportationOrder = buildTransportationOrder(holder);
            builtTransportationOrder.setTransportationOrderType(transportationOrderType);
            builtTransportationOrder.setExecutive(
                    extractExecutiveInfo(currentUser, builtTransportationOrder.getClass()));
            holder.setTransportationOrder(builtTransportationOrder);
        });

        return holders;
    }

    private TransportationOrderPrintedFormHolder buildHolder(PlanBatchDto planBatch) {
        var lastLinkedTransportationOrder =
                transportationOrderService.findLastLinkedTransportationOrder(planBatch.getId())
                        .orElse(null);

        return TransportationOrderPrintedFormHolder.of(planBatch, lastLinkedTransportationOrder);
    }

    private void saveBuiltTransportationOrders(List<TransportationOrderPrintedFormHolder> holders) {
        holders.forEach(holder -> transportationOrderService.save(holder.getTransportationOrder()));
    }

    private TransportationOrderDto buildTransportationOrder(TransportationOrderPrintedFormHolder holder) {
        PlanBatchDto planBatch = holder.getPlanBatch();
        TransportationOrderDto transportationOrder = holder.getLastLinkedTransportationOrder();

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
                .destinationCountry(planBatch.getDestinationCountry())
                .consignee(planBatch.getConsignee())
                .tariffPayer(planBatch.getTransportationTariffPayer())
                .market(planBatch.getMarket())
                .exporter(planBatch.getExporter())
                .ccd(extractField(planBatch.getCustomCargoDeclaration(), CustomCargoDeclarationDto::getExternalNumber))
                .portPositionNumber(extractField(planBatch.getTankerload(), TankerloadDto::getLoadingOrderPosition))
                .shippingDateSince(extractField(planBatch.getTankerload(), TankerloadDto::getShippingDateSince))
                .shippingDateTill(extractField(planBatch.getTankerload(), TankerloadDto::getShippingDateTill))
                .shippingPeriod(planBatch.getShippingPeriod())
                .creationDate(LocalDate.now())
                .number(generatedNumber)
                .serialNumber(serialNumber)
                .changeNumber(0)
                .planBatch(planBatch)
                .build();

        planBatch.setTransportationOrder(newTransportationOrder);

        return newTransportationOrder;
    }

    private <E, T> T extractField(E source, Function<E, T> fieldExtractor) {
        if (source == null) {
            return null;
        }
        return fieldExtractor.apply(source);
    }

    private String generateNumber(PlanBatchDto planBatch, int serialNumber) {
        String cargoType = planBatch.getCargoType() == CargoType.OIL
                ? transportationOrderPlacementBundle.getString("oilShort")
                : transportationOrderPlacementBundle.getString("oilProductShort");
        String registryNumber = planBatch.getTransportationContract().getRegistryNumber();

        String removedLetterPrefix = registryNumber.replaceAll(String.format("^%s", cargoType), "");
        String removedLeadingZeroes = removedLetterPrefix.replaceAll("^0+", "");

        return String.format("%s%s-%05d", cargoType, removedLeadingZeroes, serialNumber);
    }

    private String extractExecutiveInfo(User currentUser, Class<?> currentInstanceClass) {
        String executiveInfo = null;

        if (currentInstanceClass.equals(PlanBatchDto.class)) {
            String initials = Stream.of(currentUser.getFirstName(), currentUser.getMiddleName())
                    .filter(Objects::nonNull)
                    .map(u -> u.charAt(0))
                    .map(Objects::toString)
                    .collect(joining(".", " ", "."));

            executiveInfo = String.format("%s%s", currentUser.getLastName(), initials);
        } else if (currentInstanceClass.equals(TransportationOrderDto.class)) {
            String phoneField = currentUser.getEnclosedInformation().getPhone();

            executiveInfo = String.format("%s %s", currentUser.getFullName(), phoneField);
        }

        return executiveInfo;
    }
}
