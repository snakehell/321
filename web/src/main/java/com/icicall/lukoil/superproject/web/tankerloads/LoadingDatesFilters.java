package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.lukoil.superproject.common.web.enums.ShippingPeriodType;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Objects;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static java.util.function.BinaryOperator.maxBy;
import static java.util.function.BinaryOperator.minBy;

public interface LoadingDatesFilters {

    void setSince(YearMonth since);

    void setTill(YearMonth till);

    ShippingPeriodType getPeriodType();

    LocalDate getCharterPartyDateSince();

    LocalDate getCharterPartyDateTill();

    LocalDate getShipDateSince();

    LocalDate getShipDateTill();

    LocalDate getBillOfLadingDateSince();

    LocalDate getBillOfLadingDateTill();

    default LocalDate getReportCharterPartyDateSince() {
        return getPeriodType() == ShippingPeriodType.PERIOD
                ? getCharterPartyDateSince()
                : null;
    }

    default LocalDate getReportCharterPartyDateTill() {
        return getPeriodType() == ShippingPeriodType.PERIOD
                ? getCharterPartyDateTill()
                : null;
    }

    default LocalDate getReportShipDateSince() {
        return getPeriodType() == ShippingPeriodType.PERIOD
                ? getShipDateSince()
                : null;
    }

    default LocalDate getReportShipDateTill() {
        return getPeriodType() == ShippingPeriodType.PERIOD
                ? getShipDateTill()
                : null;
    }

    default LocalDate getReportBillOfLadingDateSince() {
        return getPeriodType() == ShippingPeriodType.PERIOD
                ? getBillOfLadingDateSince()
                : null;
    }

    default LocalDate getReportBillOfLadingDateTill() {
        return getPeriodType() == ShippingPeriodType.PERIOD
                ? getBillOfLadingDateTill()
                : null;
    }

    default void onDateSinceChange() {
        updatePeriodBoundary(
                Stream.of(getReportCharterPartyDateSince(),
                        getReportShipDateSince(),
                        getReportBillOfLadingDateSince()),
                minBy(LocalDate::compareTo),
                this::setSince);
    }

    default void onDateTillChange() {
        updatePeriodBoundary(
                Stream.of(getReportCharterPartyDateTill(),
                        getReportShipDateTill(),
                        getReportBillOfLadingDateTill()),
                maxBy(LocalDate::compareTo),
                this::setTill);
    }

    private void updatePeriodBoundary(Stream<LocalDate> dates,
                                      BinaryOperator<LocalDate> extremeSelector,
                                      Consumer<YearMonth> boundarySetter) {

        dates.filter(Objects::nonNull)
                .reduce(extremeSelector)
                .map(YearMonth::from)
                .ifPresent(boundarySetter);
    }
}
