package com.icicall.lukoil.superproject.web.transportationorders.orderplacements;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.application.transportationorders.transportationorderplacements.TransportationOrderPlacementConfig;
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
            ConsigneeNamingHelper consigneeNamingHelper) {
        return prepareToDownloadTransportationOrders(placedOrders, placementConfig, consigneeNamingHelper, false);
    }

    public TransportationOrderPlacementHolder prepareToDownloadTransportationOrders(
            List<TransportationOrderDto> placedOrders,
            TransportationOrderPlacementConfig placementConfig,
            ConsigneeNamingHelper consigneeNamingHelper,
            boolean isDraft) {
        var holders = buildHolders(placedOrders);

        var transportationOrderPrintedFormBuilder = new TransportationOrderPrintedFormBuilder(
                holders, placementConfig.getTransportationOrderPlacementBundle(), consigneeNamingHelper);

        var printedForm = transportationOrderPrintedFormBuilder.generatePrintedForm();

        return new TransportationOrderPlacementHolder(placedOrders, printedForm, isDraft);
    }

    private List<TransportationOrderPrintedFormHolder> buildHolders(List<TransportationOrderDto> placedOrders) {
        return placedOrders
                .stream()
                .map(this::buildHolder)
                .collect(Collectors.toList());
    }

    private TransportationOrderPrintedFormHolder buildHolder(TransportationOrderDto placedOrder) {
        var previousTransportationOrder =
                transportationOrderService.getByChangeNumber(
                        placedOrder.getPlanBatch().getId(),
                        placedOrder.getChangeNumber() - 1);

        return TransportationOrderPrintedFormHolder.of(placedOrder, previousTransportationOrder);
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
