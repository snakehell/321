package com.icicall.lukoil.superproject.application.transportationorders.transportationorderplacements;

import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.userpresentation.LocalUserPresentation;
import lombok.AccessLevel;
import lombok.Getter;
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

import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.YY;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.util.stream.Collectors.joining;

@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderPlacementService {
    TransportationOrderService transportationOrderService;
    TankerloadService tankerloadService;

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
                .peek(pb -> pb.setExecutive(extractExecutiveInfo(placementConfig.getUserPresentation())))
                .map(pb -> buildTransportationOrder(pb, placementConfig))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private TransportationOrderDto buildTransportationOrder(PlanBatchDto planBatch,
                                                            TransportationOrderPlacementConfig placementConfig) {
        TransportationOrderDto linkedTransportationOrder =
                transportationOrderService.findLastLinkedTransportationOrder(planBatch.getId())
                        .orElse(null);

        TankerloadDto tankerload = tankerloadService.getTankerloadFromInitialPosition(planBatch.getId());

        LocalUserPresentation userPresentation = placementConfig.getUserPresentation();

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
                .subConsignee(planBatch.getSubConsignee())
                .tariffPayer(planBatch.getTransportationTariffPayer())
                .market(planBatch.getMarket())
                .exporter(planBatch.getExporter())
                .executive(userPresentation.getFullName())
                .executivePhoneNumber(userPresentation.getPhoneNumber())
                .ccd(extractField(planBatch.getTemporaryCustomCargoDeclaration(),
                        CustomCargoDeclarationDto::getExternalNumber))
                .ccdRecipient(extractField(planBatch.getTemporaryCustomCargoDeclaration(),
                        ccd -> ccd.getRecipient().getName()))
                .portPositionNumber(extractField(tankerload, TankerloadDto::getLoadingOrderPosition))
                .shippingDateSince(extractField(tankerload, TankerloadDto::getShippingDateSince))
                .shippingDateTill(extractField(tankerload, TankerloadDto::getShippingDateTill))
                .shippingPeriod(planBatch.getShippingPeriod())
                .creationDate(LocalDate.now())
                .transportationOrderType(placementConfig.getOrderType())
                .notes(planBatch.getNote())
                .compoundType(planBatch.getCompoundType())
                .scheduleOwnerName(planBatch.getScheduleOwnerName())
                .planBatch(planBatch);

        if (linkedTransportationOrder != null) {
            builder.changeNumber(linkedTransportationOrder.getChangeNumber() + 1)
                    .serialNumber(linkedTransportationOrder.getSerialNumber())
                    .number(linkedTransportationOrder.getNumber())
                    .outgoingNumber(linkedTransportationOrder.getOutgoingNumber())
                    .outgoingNumberDate(linkedTransportationOrder.getOutgoingNumberDate());
        } else {
            int serialNumber =
                    transportationOrderService.getNextSerialNumber(planBatch.getTransportationContract().getId());
            String generatedNumber =
                    generateNumber(planBatch, serialNumber, placementConfig.getTransportationOrderPlacementBundle());

            int outgoingNumber = transportationOrderService.getNextOutgoingNumber(planBatch.getCargoType());

            builder.changeNumber(0)
                    .serialNumber(serialNumber)
                    .number(generatedNumber)
                    .outgoingNumber(outgoingNumber)
                    .outgoingNumberDate(LocalDate.now());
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
                ? buildPreviewTransportationOrder(planBatch, PrototypeTransportationOrderPropertyHolder.getEmpty())
                : buildPreviewTransportationOrder(planBatch, PrototypeTransportationOrderPropertyHolder.of(
                        lastOrder.getNumber(), lastOrder.getChangeNumber() + 1));
    }

    private TransportationOrderDto buildPreviewTransportationOrder(
            PlanBatchDto planBatch,
            PrototypeTransportationOrderPropertyHolder properties) {
        TransportationOrderPlacementConfig placementConfig = properties.getPlacementConfig();
        LocalUserPresentation userPresentation =
                extractField(placementConfig, TransportationOrderPlacementConfig::getUserPresentation);
        TankerloadDto tankerload = tankerloadService.getTankerloadFromInitialPosition(planBatch.getId());

        String executive = extractField(userPresentation, LocalUserPresentation::getFullName);
        String executivePhoneNumber = extractField(userPresentation, LocalUserPresentation::getPhoneNumber);

        var builder = TransportationOrderDto.builder()
                .number(properties.getNumber())
                .consignor(planBatch.getConsignor())
                .transportationContract(planBatch.getTransportationContract())
                .material(planBatch.getMaterial())
                .quantity(extractField(planBatch.getAmount(), AmountDto::getValue))
                .headLossCalculated(planBatch.isHeadLossCalculated())
                .producer(planBatch.getProducer())
                .departurePoint(planBatch.getDeparturePoint())
                .destinationPoint(planBatch.getDestinationPoint())
                .salesPlace(planBatch.getSalesPlace())
                .destinationCountry(planBatch.getDestinationCountry())
                .consignee(planBatch.getConsignee())
                .subConsignee(planBatch.getSubConsignee())
                .tariffPayer(planBatch.getTransportationTariffPayer())
                .market(planBatch.getMarket())
                .exporter(planBatch.getExporter())
                .executive(executive)
                .executivePhoneNumber(executivePhoneNumber)
                .ccd(extractField(planBatch.getTemporaryCustomCargoDeclaration(),
                        CustomCargoDeclarationDto::getExternalNumber))
                .ccdRecipient(extractField(planBatch.getTemporaryCustomCargoDeclaration(),
                        ccd -> ccd.getRecipient().getName()))
                .portPositionNumber(extractField(tankerload, TankerloadDto::getLoadingOrderPosition))
                .shippingDateSince(extractField(tankerload, TankerloadDto::getShippingDateSince))
                .shippingDateTill(extractField(tankerload, TankerloadDto::getShippingDateTill))
                .shippingPeriod(planBatch.getShippingPeriod())
                .notes(planBatch.getNote())
                .compoundType(planBatch.getCompoundType())
                .transportationOrderType(extractField(
                        placementConfig, TransportationOrderPlacementConfig::getOrderType))
                .scheduleOwnerName(planBatch.getScheduleOwnerName())
                .planBatch(planBatch);

        Integer changeNumber = properties.getChangeNumber();
        if (changeNumber != null) {
            builder.changeNumber(changeNumber);
        }

        return builder.build();
    }

    public TransportationOrderDto buildDraftTransportationOrder(PlanBatchDto planBatch,
                                                                TransportationOrderPlacementConfig placementConfig) {
        String draftNumberName = placementConfig.getTransportationOrderPlacementBundle().getString("draft");

        return buildPreviewTransportationOrder(planBatch, PrototypeTransportationOrderPropertyHolder.of(
                draftNumberName, null, placementConfig));
    }

    private String generateNumber(PlanBatchDto planBatch,
                                  int serialNumber,
                                  ResourceBundle transportationOrderPlacementBundle) {
        String cargoType = planBatch.getCargoType() == CargoType.OIL
                ? transportationOrderPlacementBundle.getString("oilShort")
                : transportationOrderPlacementBundle.getString("oilProductShort");

        ContractDto transportationContract = planBatch.getTransportationContract();
        String lastTwoDigitsOfYear = DateUtils.getDateFormatter(YY).format(transportationContract.getStartDate());
        String registryNumber = transportationContract.getRegistryNumber();

        String lastThreeDigitRegistryNumber = registryNumber.substring(
                Math.max(0, registryNumber.length() - 3));

        return String.format("%s%s%s-%05d", cargoType, lastTwoDigitsOfYear, lastThreeDigitRegistryNumber, serialNumber);
    }

    private String extractExecutiveInfo(LocalUserPresentation currentUser) {
        String initials = Stream.of(currentUser.getFirstName(), currentUser.getMiddleName())
                .filter(Objects::nonNull)
                .map(u -> u.charAt(0))
                .map(Objects::toString)
                .collect(joining(".", " ", "."));

        return String.format("%s%s", currentUser.getLastName(), initials);
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    private static class PrototypeTransportationOrderPropertyHolder {
        String number;
        Integer changeNumber;
        TransportationOrderPlacementConfig placementConfig;

        private PrototypeTransportationOrderPropertyHolder() {

        }

        private PrototypeTransportationOrderPropertyHolder(String number,
                                                           Integer changeNumber) {
            this(number, changeNumber, null);
        }

        private PrototypeTransportationOrderPropertyHolder(String number,
                                                           Integer changeNumber,
                                                           TransportationOrderPlacementConfig placementConfig) {
            this.number = number;
            this.changeNumber = changeNumber;
            this.placementConfig = placementConfig;
        }

        private static PrototypeTransportationOrderPropertyHolder getEmpty() {
            return new PrototypeTransportationOrderPropertyHolder();
        }

        private static PrototypeTransportationOrderPropertyHolder of(String number, Integer changeNumber) {
            return new PrototypeTransportationOrderPropertyHolder(number, changeNumber);
        }

        private static PrototypeTransportationOrderPropertyHolder of(
                String number,
                Integer changeNumber,
                TransportationOrderPlacementConfig placementConfig) {
            return new PrototypeTransportationOrderPropertyHolder(number, changeNumber, placementConfig);
        }
    }
}
