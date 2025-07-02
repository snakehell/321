package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.lukoil.superproject.common.externalencoding.ExternalDescriptionsMatchingHelper;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.utils.BigDecimalUtils;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Supplier;

import static com.icicall.lukoil.superproject.common.web.counterparties.Role.NPZ;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PlannedOrderUtils {

    public static BooleanSupplier createChangeSupplier(Supplier<BigDecimal> currentSupplier,
                                                       Supplier<BigDecimal> previousSupplier) {

        return () -> !BigDecimalUtils.isEqual(currentSupplier.get(), previousSupplier.get(), true);
    }

    public static boolean isValueChanged(boolean correction, BooleanSupplier changed) {
        return correction && changed.getAsBoolean();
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
}
