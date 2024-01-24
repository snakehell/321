package com.icicall.lukoil.superproject.web.transportationorders.orderplacements;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.application.transportationorders.transportationorderplacements.TransportationOrderPlacementConfig;
import com.icicall.lukoil.superproject.common.externalencoding.ExternalDescriptionsMatchingHelper;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderOperationType;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderType;
import com.icicall.lukoil.superproject.common.web.userpresentation.LocalUserPresentation;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedFormBuilder;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedFormHolder;
import com.icicall.lukoil.superproject.web.utils.ConsigneeNamingHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderPlacementProcessor {
    TransportationOrderService transportationOrderService;
    UserService userService;

    public TransportationOrderPlacementHolder prepareToDownloadTransportationOrders(
            List<TransportationOrderDto> placedOrders,
            TransportationOrderPlacementConfig placementConfig,
            ConsigneeNamingHelper consigneeNamingHelper,
            ExternalDescriptionsMatchingHelper matchingHelper) {
        return prepareToDownloadTransportationOrders(
                placedOrders,
                placementConfig,
                consigneeNamingHelper,
                false,
                matchingHelper);
    }

    public TransportationOrderPlacementHolder prepareToDownloadTransportationOrders(
            List<TransportationOrderDto> placedOrders,
            TransportationOrderPlacementConfig placementConfig,
            ConsigneeNamingHelper consigneeNamingHelper,
            boolean isDraft,
            ExternalDescriptionsMatchingHelper matchingHelper) {
        var holders = buildHolders(placedOrders, placementConfig, isDraft);

        var transportationOrderPrintedFormBuilder = new TransportationOrderPrintedFormBuilder(
                holders,
                placementConfig.getTransportationOrderPlacementBundle(),
                consigneeNamingHelper,
                matchingHelper);

        var printedForm = transportationOrderPrintedFormBuilder.generatePrintedForm();

        return new TransportationOrderPlacementHolder(placedOrders, printedForm, isDraft);
    }

    private List<TransportationOrderPrintedFormHolder> buildHolders(List<TransportationOrderDto> placedOrders,
                                                                    TransportationOrderPlacementConfig placementConfig,
                                                                    boolean isDraft) {
        var previousOrderFromMultiple = !isDraft && placementConfig.isMultipleCorrection()
                ? getPreviousOrderWithMultipleType(placedOrders)
                : null;

        return placedOrders
                .stream()
                .map(order -> TransportationOrderPrintedFormHolder.of(order, previousOrderFromMultiple))
                .collect(Collectors.toList());
    }

    private TransportationOrderDto getPreviousOrderWithMultipleType(List<TransportationOrderDto> placedOrders) {
        var placedOrder = placedOrders.stream()
                .findAny()
                .orElseThrow(() -> new IllegalStateException("Transportation order is not present"));

        var outgoingNumber = placedOrder.getOutgoingNumber();
        var changeNumber = placedOrder.getChangeNumber();

        return findTransportationOrderWithPreviousChangeNumber(placedOrders, changeNumber - 1)
                .or(() -> transportationOrderService.findOrderWithPreviousChangeNumberByOutgoingNumber(outgoingNumber))
                .orElseThrow(() -> new IllegalStateException("Previous transportation order is not present"));
    }

    private Optional<TransportationOrderDto> findTransportationOrderWithPreviousChangeNumber(
            List<TransportationOrderDto> placedOrders, int changeNumber) {
        return placedOrders.stream()
                .map(TransportationOrderDto::getPreviousTransportationOrder)
                .filter(previousOrder -> previousOrder.getChangeNumber() == changeNumber)
                .findAny();
    }

    public TransportationOrderPlacementConfig getPlacementConfig(
            String userId,
            TransportationOrderType type,
            TransportationOrderOperationType operationType,
            ResourceBundle transportationOrderPlacementBundle) {
        User currentUser = userService.build(userId, true);

        return new TransportationOrderPlacementConfig() {
            @Override
            public LocalUserPresentation getUserPresentation() {
                return LocalUserPresentation.builder()
                        .firstName(currentUser.getFirstName())
                        .lastName(currentUser.getLastName())
                        .middleName(currentUser.getMiddleName())
                        .phoneNumber(currentUser.getEnclosedInformation().getPhone())
                        .build();
            }

            @Override
            public TransportationOrderType getOrderType() {
                return type;
            }

            @Override
            public TransportationOrderOperationType getOperationType() {
                return operationType;
            }

            @Override
            public ResourceBundle getTransportationOrderPlacementBundle() {
                return transportationOrderPlacementBundle;
            }
        };
    }
}
