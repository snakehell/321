package com.icicall.lukoil.superproject.common.web.portshipments;

import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionShipmentStatus;
import com.icicall.lukoil.superproject.common.web.utils.LocalizedNameProvider;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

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
        BuyerData buyer;
        List<String> destinations;
        LocalDate charterPartyDate;
    }

    @Getter
    @NoArgsConstructor
    public static class BuyerData implements LocalizedNameProvider {
        @Setter
        UUID id;
        List<String> names = new ArrayList<>();
        List<String> englishNames = new ArrayList<>();

        public BuyerData(UUID id, Collection<String> names, Collection<String> englishNames) {
            this.id = id;
            if (names != null) {
                this.names.addAll(names);
            }
            if (englishNames != null) {
                this.englishNames.addAll(englishNames);
            }
        }

        @Override
        public String getName() {
            return convert(names);
        }

        @Override
        public String getEnglishName() {
            return convert(englishNames);
        }

        private String convert(Collection<String> strings) {
            return Objects.requireNonNullElse(strings, Collections.<String>emptyList())
                    .stream()
                    .distinct()
                    .collect(Collectors.joining(", "));
        }
    }
}
