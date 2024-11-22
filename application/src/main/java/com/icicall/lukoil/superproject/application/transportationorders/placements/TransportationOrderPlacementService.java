package com.icicall.lukoil.superproject.application.transportationorders.placements;

import com.icicall.lukoil.superproject.application.transportationorders.placements.processors.TransportationOrderPlacementProcessor;
import com.icicall.lukoil.superproject.common.web.counterparties.ConsigneeNaming;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderOperationType;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderType;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.TransportationOrderPlacementConfig;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.TransportationOrderPlacementContext;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.TransportationOrderPlacementResult;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.BiFunction;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderPlacementService {
    @Qualifier("transportationOrderPlacementProcessorSingle")
    TransportationOrderPlacementProcessor transportationOrderPlacementProcessorSingle;
    @Qualifier ("transportationOrderPlacementProcessorMultiple")
    TransportationOrderPlacementProcessor transportationOrderPlacementProcessorMultiple;

    /**
     * Метод позволяет инициировать размещение Заказа в зависимости от его типа.
     * @param placementContext Контекст размещения Заказа
     * @return Контекст размещения заказа.
     */
    @Transactional
    public TransportationOrderPlacementResult placeOrder(
            @NonNull TransportationOrderPlacementContext placementContext) throws IOException {
        validate(placementContext);

        val localPlacementContext = placementContext.toBuilder().build();

        TransportationOrderType orderType = localPlacementContext.getPlacementConfig().getOrderType();

        return orderType == TransportationOrderType.SINGLE
                ? transportationOrderPlacementProcessorSingle.place(localPlacementContext)
                : transportationOrderPlacementProcessorMultiple.place(localPlacementContext);
    }

    /**
     * Метод позволяет инициировать размещение Заказа с типом Черновик.
     * @param placementContext Контекст размещения Заказа
     * @return Контекст размещения заказа.
     */
    public TransportationOrderPlacementResult buildDraft(
            @NonNull TransportationOrderPlacementContext placementContext) throws IOException {
        validate(placementContext);

        val localPlacementContext = placementContext.toBuilder().build();

        TransportationOrderType orderType = localPlacementContext.getPlacementConfig().getOrderType();

        return orderType == TransportationOrderType.SINGLE
                ? transportationOrderPlacementProcessorSingle.buildDraft(localPlacementContext)
                : transportationOrderPlacementProcessorMultiple.buildDraft(localPlacementContext);
    }

    /**
     * Метод позволяет получить Превью представление Заказа.
     * @param placementContext Контекст размещения Заказа
     * @return Контекст размещения заказа.
     */
    public TransportationOrderPlacementResult buildPreview(
            @NonNull TransportationOrderPlacementContext placementContext) {
        validate(placementContext);

        val localPlacementContext = placementContext.toBuilder().build();

        TransportationOrderType orderType = localPlacementContext.getPlacementConfig().getOrderType();

        if (TransportationOrderType.MULTIPLE == orderType) {
            throw new UnsupportedOperationException(
                    "Unsupported operation to build preview for MULTIPLE transportation order type");
        }

        return transportationOrderPlacementProcessorSingle.buildPreview(localPlacementContext);
    }

    private void validate(@NonNull TransportationOrderPlacementContext placementContext) {
        if (placementContext.getPlacementConfig() == null) {
            throw new IllegalStateException("Null placement config while placing transportation order");
        }
    }

    public TransportationOrderPlacementConfig getPlacementConfig(
            ResponsiblePersonDto executive,
            TransportationOrderType transportationOrderType,
            TransportationOrderOperationType transportationOrderOperationType,
            ResourceBundle transportationOrderPlacementBundle,
            BiFunction<ResourceBundle, Enum<?>, String> enumFromBundle,
            ConsigneeNaming consigneeNamingHelper,
            BiFunction<String, List<String>, String> generateExcelDocumentFileName) {
        return new TransportationOrderPlacementConfig() {
            @Override
            public ResponsiblePersonDto getUserPresentation() {
                return executive;
            }

            @Override
            public TransportationOrderType getOrderType() {
                return transportationOrderType;
            }

            @Override
            public TransportationOrderOperationType getOperationType() {
                return transportationOrderOperationType;
            }

            @Override
            public boolean isDraft() {
                return false;
            }

            @Override
            public boolean isPreview() {
                return false;
            }

            @Override
            public ResourceBundle getTransportationOrderPlacementBundle() {
                return transportationOrderPlacementBundle;
            }

            @Override
            public BiFunction<ResourceBundle, Enum<?>, String> getEnumDescriptionFromBundle() {
                return enumFromBundle;
            }

            @Override
            public ConsigneeNaming getConsigneeNamingHelper() {
                return consigneeNamingHelper;
            }

            @Override
            public BiFunction<String, List<String>, String> getGenerateFileNameFunction() {
                return generateExcelDocumentFileName;
            }
        };
    }

    public TransportationOrderPlacementConfig getDraftPlacementConfig(
            ResponsiblePersonDto executive,
            TransportationOrderType transportationOrderType,
            TransportationOrderOperationType transportationOrderOperationType,
            ResourceBundle transportationOrderPlacementBundle,
            BiFunction<ResourceBundle, Enum<?>, String> enumFromBundle,
            ConsigneeNaming consigneeNamingHelper,
            BiFunction<String, List<String>, String> generateExcelDocumentFileName) {
        return new TransportationOrderPlacementConfig() {
            @Override
            public ResponsiblePersonDto getUserPresentation() {
                return executive;
            }

            @Override
            public TransportationOrderType getOrderType() {
                return transportationOrderType;
            }

            @Override
            public TransportationOrderOperationType getOperationType() {
                return transportationOrderOperationType;
            }

            @Override
            public boolean isDraft() {
                return true;
            }

            @Override
            public boolean isPreview() {
                return false;
            }

            @Override
            public ResourceBundle getTransportationOrderPlacementBundle() {
                return transportationOrderPlacementBundle;
            }

            @Override
            public BiFunction<ResourceBundle, Enum<?>, String> getEnumDescriptionFromBundle() {
                return enumFromBundle;
            }

            @Override
            public ConsigneeNaming getConsigneeNamingHelper() {
                return consigneeNamingHelper;
            }

            @Override
            public BiFunction<String, List<String>, String> getGenerateFileNameFunction() {
                return generateExcelDocumentFileName;
            }
        };
    }

    public TransportationOrderPlacementConfig getPreviewPlacementConfig(
            ResponsiblePersonDto executive,
            TransportationOrderType transportationOrderType,
            ResourceBundle transportationOrderPlacementBundle) {
        return new TransportationOrderPlacementConfig() {
            @Override
            public ResponsiblePersonDto getUserPresentation() {
                return executive;
            }

            @Override
            public TransportationOrderType getOrderType() {
                return transportationOrderType;
            }

            @Override
            public TransportationOrderOperationType getOperationType() {
                return null;
            }

            @Override
            public boolean isDraft() {
                return false;
            }

            @Override
            public boolean isPreview() {
                return true;
            }

            @Override
            public ResourceBundle getTransportationOrderPlacementBundle() {
                return transportationOrderPlacementBundle;
            }

            @Override
            public BiFunction<ResourceBundle, Enum<?>, String> getEnumDescriptionFromBundle() {
                return null;
            }

            @Override
            public ConsigneeNaming getConsigneeNamingHelper() {
                return null;
            }

            @Override
            public BiFunction<String, List<String>, String> getGenerateFileNameFunction() {
                return null;
            }
        };
    }
}
