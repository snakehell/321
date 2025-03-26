package com.icicall.lukoil.superproject.common.web.portshipments;

import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionShipmentStatus;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Value
@Builder
public class PortShipmentDto {
    PortShipmentGroupItem port;
    String position;
    LocalDate shippingDateSince;
    LocalDate shippingDateTill;
    String tankerName;
    BigDecimal plannedVolume;
    TankerloadPositionShipmentStatus status;
    String tankerFlag;
    CounterpartyDto surveyor;
    String tankerloadDestination;
    List<String> notes;
    List<ActData> acts;
    List<PlanBatchData> planBatches;
    List<InstructionData> instructions;

    @Value
    @Builder
    public static class ActData {
        LocalDate date;
        LocalDate deliveryDate;
        VolumeHolder volumeHolder;

        @Value
        @Builder
        public static class VolumeHolder {
            BigDecimal netVolume;
            BigDecimal grossVolume;
            BigDecimal barrelVolume;
        }
    }

    @Value
    @Builder
    public static class PlanBatchData {
        OilTypeDto oilType;
        ContractDto contract;
    }

    @Value
    @Builder
    public static class InstructionData {
        CounterpartyDto buyer;
        List<String> destinations;
        LocalDate charterPartyDate;
    }
}
