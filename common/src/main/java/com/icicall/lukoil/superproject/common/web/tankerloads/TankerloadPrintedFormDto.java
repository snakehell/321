package com.icicall.lukoil.superproject.common.web.tankerloads;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.utils.NameHolder;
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
    NameHolder departurePoint;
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
    NameHolder surveyor;
    List<NameHolder> cargoNames;
    List<DocumentInfo> transshipmentActs;
    List<PlanBatchData> planBatches;
    List<InstructionData> instructions;
    String unloadPoint;
    List<String> positionContractNumbers;
    List<NameHolder> positionCustomers;

    @Value
    @Builder
    public static class PlanBatchData {
        Integer planBatchId;
        String contracts;
        String routeTelegramNumber;
    }

    @Value
    @Builder
    public static class InstructionData {
        String number;
        LocalDate charterPartyDate;
        NameHolder buyer;
        List<String> unloadPoints;
    }
}
