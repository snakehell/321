package com.icicall.lukoil.superproject.application.transportationorders.transportationorderplacements;

import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderType;
import com.icicall.lukoil.superproject.common.web.userpresentation.LocalUserPresentation;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.joining;

@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderPlacementService {
    final TransportationOrderService transportationOrderService;

    public List<TransportationOrderDto> save(List<PlanBatchDto> planBatches,
                                             TransportationOrderType transportationOrderType,
                                             LocalUserPresentation userPresentation,
                                             ResourceBundle transportationOrderPlacementBundle) {
        var transportationOrders = build(
                planBatches,
                transportationOrderType,
                userPresentation,
                transportationOrderPlacementBundle);

        transportationOrders.forEach(transportationOrderService::save);

        return transportationOrders;
    }

    private List<TransportationOrderDto> build(
            List<PlanBatchDto> planBatches,
            TransportationOrderType transportationOrderType,
            LocalUserPresentation userPresentation,
            ResourceBundle transportationOrderPlacementBundle) {
        return planBatches.stream().map(pb -> {
            pb.setExecutive(extractExecutiveInfo(userPresentation, pb.getClass()));
            var builtTransportationOrder = buildTransportationOrder(pb, transportationOrderPlacementBundle);
            builtTransportationOrder.setTransportationOrderType(transportationOrderType);
            builtTransportationOrder.setExecutive(
                    extractExecutiveInfo(userPresentation, builtTransportationOrder.getClass()));
            return builtTransportationOrder;
        })
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private TransportationOrderDto buildTransportationOrder(PlanBatchDto planBatch,
                                                            ResourceBundle transportationOrderPlacementBundle) {
        TransportationOrderDto linkedTransportationOrder =
                transportationOrderService.findLastLinkedTransportationOrder(planBatch.getId())
                        .orElse(null);

        TransportationOrderDto.TransportationOrderDtoBuilder builder = TransportationOrderDto.builder()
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
                .planBatch(planBatch);

        if (linkedTransportationOrder != null) {
            builder.changeNumber(linkedTransportationOrder.getChangeNumber() + 1)
                    .serialNumber(linkedTransportationOrder.getSerialNumber())
                    .number(linkedTransportationOrder.getNumber());
        } else {
            int serialNumber =
                    transportationOrderService.getNextSerialNumber(planBatch.getTransportationContract().getId());
            String generatedNumber = generateNumber(planBatch, serialNumber, transportationOrderPlacementBundle);

            builder.changeNumber(0)
                    .serialNumber(serialNumber)
                    .number(generatedNumber);
        }

        var newTransportationOrder = builder.build();

        planBatch.setTransportationOrder(newTransportationOrder);

        return newTransportationOrder;
    }

    private <E, T> T extractField(E source, Function<E, T> fieldExtractor) {
        if (source == null) {
            return null;
        }
        return fieldExtractor.apply(source);
    }

    private String generateNumber(PlanBatchDto planBatch,
                                  int serialNumber,
                                  ResourceBundle transportationOrderPlacementBundle) {
        String cargoType = planBatch.getCargoType() == CargoType.OIL
                ? transportationOrderPlacementBundle.getString("oilShort")
                : transportationOrderPlacementBundle.getString("oilProductShort");
        String registryNumber = planBatch.getTransportationContract().getRegistryNumber();

        String removedLetterPrefix = registryNumber.replaceAll(String.format("^%s", cargoType), "");
        String removedLeadingZeroes = removedLetterPrefix.replaceAll("^0+", "");

        return String.format("%s%s-%05d", cargoType, removedLeadingZeroes, serialNumber);
    }

    private String extractExecutiveInfo(LocalUserPresentation currentUser, Class<?> currentInstanceClass) {
        String executiveInfo = null;

        if (currentInstanceClass.equals(PlanBatchDto.class)) {
            String initials = Stream.of(currentUser.getFirstName(), currentUser.getMiddleName())
                    .filter(Objects::nonNull)
                    .map(u -> u.charAt(0))
                    .map(Objects::toString)
                    .collect(joining(".", " ", "."));

            executiveInfo = String.format("%s%s", currentUser.getLastName(), initials);
        } else if (currentInstanceClass.equals(TransportationOrderDto.class)) {
            String phoneField = currentUser.getPhoneNumber();

            executiveInfo = String.format("%s %s", currentUser.getFullName(), phoneField);
        }

        return executiveInfo;
    }
}
