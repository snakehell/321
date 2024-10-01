package com.icicall.lukoil.superproject.common.web.cargomovement;

import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadData;
import com.icicall.lukoil.superproject.common.web.utils.TankerloadNamingUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Value;
import lombok.val;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

@Value
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class NominationPositionsReportDto implements Serializable {
    String info;
    LocalDate minSinceDate;
    LocalDate maxSinceDate;

    //TODO: refactor
    public static NominationPositionsReportDto of(List<TankerloadData> tankerloads) {
        if (tankerloads == null || tankerloads.isEmpty()) {
            return new NominationPositionsReportDto(null, null, null);
        }

        tankerloads.sort(comparing(TankerloadData::getShippingDateSince, nullsLast(naturalOrder()))
                .thenComparing(TankerloadData::getShippingDateTill, nullsLast(naturalOrder()))
                .thenComparing(TankerloadData::getLoadingOrderPosition, nullsLast(naturalOrder()))
                .thenComparing(TankerloadData::getTankerName, nullsLast(naturalOrder())));

        val info = tankerloads.stream()
                .map(TankerloadNamingUtils::buildTankerloadName)
                .collect(Collectors.joining(System.lineSeparator()));

        return new NominationPositionsReportDto(info,
                tankerloads.get(0).getShippingDateSince(),
                tankerloads.get(tankerloads.size() - 1).getShippingDateSince());
    }
}
