package com.icicall.lukoil.superproject.application.transportationorders.transportationorderplacements;

import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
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
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.util.stream.Collectors.joining;

@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderPlacementService {
    final TransportationOrderService transportationOrderService;

    public List<TransportationOrderDto> placeOrders(List<PlanBatchDto> planBatches,
                                                    TransportationOrderPlacementConfig placementConfig) {
        var transportationOrders = buildTransportationOrders(planBatches, placementConfig);

        transportationOrders.forEach(transportationOrderService::save);

        return transportationOrders;
    }

    private List<TransportationOrderDto> buildTransportationOrders(List<PlanBatchDto> planBatches,
                                                                   TransportationOrderPlacementConfig placementConfig) {
        return planBatches
                .stream()
                .peek(pb -> pb.setExecutive(extractExecutiveInfo(placementConfig.getUserPresentation(), pb.getClass())))
                .map(pb -> buildTransportationOrder(pb, placementConfig))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private TransportationOrderDto buildTransportationOrder(PlanBatchDto planBatch,
                                                            TransportationOrderPlacementConfig placementConfig) {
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
                .salesPlace(planBatch.getSalesPlace())
                .destinationCountry(planBatch.getDestinationCountry())
                .consignee(planBatch.getConsignee())
                .tariffPayer(planBatch.getTransportationTariffPayer())
                .market(planBatch.getMarket())
                .exporter(planBatch.getExporter())
                .executive(extractExecutiveInfo(placementConfig.getUserPresentation(), TransportationOrderDto.class))
                .ccd(extractField(planBatch.getCustomCargoDeclaration(), CustomCargoDeclarationDto::getExternalNumber))
                .portPositionNumber(extractField(planBatch.getTankerload(), TankerloadDto::getLoadingOrderPosition))
                .shippingDateSince(extractField(planBatch.getTankerload(), TankerloadDto::getShippingDateSince))
                .shippingDateTill(extractField(planBatch.getTankerload(), TankerloadDto::getShippingDateTill))
                .shippingPeriod(planBatch.getShippingPeriod())
                .creationDate(LocalDate.now())
                .transportationOrderType(placementConfig.getOrderType())
                .notes(planBatch.getNote())
                .planBatch(planBatch);

        if (linkedTransportationOrder != null) {
            builder.changeNumber(linkedTransportationOrder.getChangeNumber() + 1)
                    .serialNumber(linkedTransportationOrder.getSerialNumber())
                    .number(linkedTransportationOrder.getNumber())
                    .outgoingMonthNumber(linkedTransportationOrder.getOutgoingMonthNumber())
                    .outgoingNumberFull(linkedTransportationOrder.getOutgoingNumberFull());
        } else {
            ResourceBundle transpOrderPlacementBundle = placementConfig.getTransportationOrderPlacementBundle();
            int serialNumber =
                    transportationOrderService.getNextSerialNumber(planBatch.getTransportationContract().getId());
            String generatedNumber = generateNumber(planBatch, serialNumber, transpOrderPlacementBundle);
            int outgoingNumber = transportationOrderService.getNextOutgoingNumberByCurrentMonth();
            String outgoingNumberFull =
                    generateOutgoingNumberFull(planBatch.getCargoType(), outgoingNumber, transpOrderPlacementBundle);

            builder.changeNumber(0)
                    .serialNumber(serialNumber)
                    .number(generatedNumber)
                    .outgoingMonthNumber(outgoingNumber)
                    .outgoingNumberFull(outgoingNumberFull);
        }

        var newTransportationOrder = builder.build();

        planBatch.setTransportationOrder(newTransportationOrder);

        return newTransportationOrder;
    }

    public TransportationOrderDto buildPreviewTransportationOrder(PlanBatchDto planBatch,
                                                                  TransportationOrderDto lastOrder) {
        if (planBatch.getId() == null) {
            return null;
        }

        return lastOrder == null
                ? buildPreviewTransportationOrder(planBatch, null, null)
                : buildPreviewTransportationOrder(planBatch, lastOrder.getNumber(), lastOrder.getChangeNumber() + 1);
    }

    private TransportationOrderDto buildPreviewTransportationOrder(PlanBatchDto planBatch,
                                                                   String number,
                                                                   Integer changeNumber) {
        var builder = TransportationOrderDto.builder()
                .number(number)
                .consignor(planBatch.getConsignor())
                .transportationContract(planBatch.getTransportationContract())
                .material(planBatch.getMaterial())
                .quantity(extractField(planBatch.getAmount(), AmountDto::getValue))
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
                .notes(planBatch.getNote())
                .planBatch(planBatch);

        if (changeNumber != null) {
            builder.changeNumber(changeNumber);
        }

        return builder.build();
    }

    private String generateNumber(PlanBatchDto planBatch,
                                  int serialNumber,
                                  ResourceBundle transportationOrderPlacementBundle) {
        String cargoTypeFromBundle =
                getCargoTypeShortFromBundle(planBatch.getCargoType(), transportationOrderPlacementBundle);
        String registryNumber = planBatch.getTransportationContract().getRegistryNumber();

        String removedLetterPrefix = registryNumber.replaceAll(String.format("^%s", cargoTypeFromBundle), "");
        String removedLeadingZeroes = removedLetterPrefix.replaceAll("^0+", "");

        return String.format("%s%s-%05d", cargoTypeFromBundle, removedLeadingZeroes, serialNumber);
    }

    private String generateOutgoingNumberFull(CargoType cargoType,
                                              Integer outgoingNumberByCurrentMonth,
                                              ResourceBundle transportationOrderPlacementBundle) {
        return String.format("%s-%s-%s",
                getCargoTypeShortFromBundle(cargoType, transportationOrderPlacementBundle),
                DateUtils.getMonthFormatter().format(LocalDate.now()),
                outgoingNumberByCurrentMonth);
    }

    private String getCargoTypeShortFromBundle(CargoType cargoType,
                                               ResourceBundle transportationOrderPlacementBundle) {
        return cargoType == CargoType.OIL
                ? transportationOrderPlacementBundle.getString("oilShort")
                : transportationOrderPlacementBundle.getString("oilProductShort");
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
