package com.icicall.lukoil.superproject.common.web.tankerloads;

import java.time.LocalDate;

public interface LoadingDatesSearchCriteria {
    LocalDate getCharterPartyDateSince();

    LocalDate getCharterPartyDateTill();

    LocalDate getShipDateSince();

    LocalDate getShipDateTill();

    LocalDate getBillOfLadingDateSince();

    LocalDate getBillOfLadingDateTill();
}
