package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.lukoil.superproject.common.externalencoding.ExternalDescriptionsMatchingHelper;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.OrderItem;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingSalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.utils.BigDecimalUtils;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.counterparties.Role.NPZ;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.web.utils.Constants.COMMA;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PlannedOrderUtils {

    public static BooleanSupplier createChangeSupplier(Supplier<BigDecimal> currentSupplier,
                                                       Supplier<BigDecimal> previousSupplier) {

        return () -> !BigDecimalUtils.isEqual(currentSupplier.get(), previousSupplier.get(), true);
    }

    public static boolean isValueChanged(boolean correction, BooleanSupplier changed) {
        return correction && changed.getAsBoolean();
    }

    public static Set<SettingSalesPlaceDto> findSalesPlace(@NonNull CounterpartyDto producer,
                                                           @NonNull RouteNodeDto departurePoint,
                                                           @NonNull MaterialTechnicalResourceNodeDto product,
                                                           List<CargoFlowDto> cargoFlows) {
        if (CollectionUtils.isEmpty(cargoFlows)) {
            return Collections.emptySet();
        }

        return cargoFlows.stream()
                .filter(c -> c.hasProductMatching(p -> Objects.equals(p, product)))
                .filter(c -> producer.equals(c.getProducer()) && departurePoint.equals(c.getDeparturePoint()))
                .map(CargoFlowDto::getSalesPlace)
                .distinct()
                .map(PlannedOrderUtils::convertSalesPlace)
                .collect(Collectors.toSet());
    }

    private static SettingSalesPlaceDto convertSalesPlace(SalesPlaceDto salesPlace) {
        return SettingSalesPlaceDto.builder()
                .salesPlace(salesPlace)
                .selected(false)
                .build();
    }

    public static <T> Comparator<T> createSalesPlaceComparator(Function<T, SalesPlaceDto> salesPlaceExtractor,
                                                               ExternalDescriptionsMatchingHelper matchingHelper) {
        return Comparator.comparing((T item) -> !hasSubConsigneeWithNpzRole(salesPlaceExtractor.apply(item)))
                .thenComparing(item -> matchingHelper.getDescription(
                                        salesPlaceExtractor.apply(item),
                                        SalesPlaceDto::getCode,
                                        ExternalEncodingDictionaryDocumentType.SALES_PLACE)
                                .orElse(null),
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(item -> salesPlaceExtractor.apply(item).getName());
    }

    private static boolean hasSubConsigneeWithNpzRole(SalesPlaceDto salesPlace) {
        CounterpartyDto subConsignee = salesPlace.getSubConsignee();
        return subConsignee != null && subConsignee.hasRole(NPZ);
    }

    public static BigDecimal setScale(BigDecimal amount) {
        return amount != null
                ? amount.setScale(0, RoundingMode.HALF_UP)
                : null;
    }

    public static BigDecimal getRoundedAmount(OrderItem item) {
        return getRoundedAmount(() -> extractField(item, OrderItem::getAmount));
    }

    public static BigDecimal getRoundedAmount(@NonNull Supplier<BigDecimal> amountSupplier) {
        return Optional.ofNullable(amountSupplier.get())
                .map(PlannedOrderUtils::setScale)
                .orElse(BigDecimal.ZERO);
    }

    public static void showMessages(List<String> items,
                                    ResourceBundle bundle,
                                    String messageKey) {

        showMessages(items, bundle, messageKey, ToastAssistant::showInfo);
    }

    public static void showMessages(List<String> items,
                                    ResourceBundle bundle,
                                    String messageKey,
                                    Consumer<String> messageHandler) {

        if (!items.isEmpty()) {
            String message = MessageFormat.format(bundle.getString(messageKey), String.join(COMMA, items));
            messageHandler.accept(message);
        }
    }
}
