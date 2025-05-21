package com.icicall.lukoil.superproject.common.web.tankerloads;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActContent;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class TankerloadPrintedFormDto {
    UUID tankerloadId;
    CargoType cargoType;
    boolean deleted;
    LoadingStatus loadingStatus;
    String departurePointName;
    String loadingOrderPosition;
    String berth;
    Date shippingDateSince;
    Date shippingDateTill;
    Date actualLoadingDate;
    String tankerName;
    String tankerFlag;
    BigDecimal plannedGrossVolume;
    BigDecimal plannedNetVolume;
    BigDecimal shippedGrossVolume;
    BigDecimal shippedNetVolume;
    BigDecimal shippedBarrels;
    String surveyorName;
    List<TransshipmentActContent> transshipmentActs;
    List<PlanBatchData> planBatches;
    List<InstructionData> instructions;

    @Value
    @Builder
    public static class PlanBatchData {
        Integer planBatchId;
        String contracts;
        String routeTelegramNumber;
        String cargo;
    }

    @Value
    @Builder
    public static class InstructionData {
        String number;
        LocalDate charterPartyDate;
        String buyerName;
        List<String> unloadPoints;
    }
}
