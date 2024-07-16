package com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ActsDistributionInfo {
    boolean selected;
    String routeTelegramNumber;
    BigDecimal headDistributed;
    BigDecimal tailDistributed;
    BigDecimal unavailableHeadDistribution;
    BigDecimal lossCoefficient;
    String producerName;
    BigDecimal headMass;
    BigDecimal tailMass;
    @Builder.Default
    List<AvailableDistribution> availableHeadDistribution = new ArrayList<>();
    @Builder.Default
    List<AvailableDistribution> availableTailDistribution = new ArrayList<>();

    public BigDecimal getAvailableForDistributionOnHead() {
        return calculateAvailableForDistribution(availableHeadDistribution);
    }

    public BigDecimal getAvailableForDistributionOnTail() {
        return calculateAvailableForDistribution(availableTailDistribution);
    }

    private BigDecimal calculateAvailableForDistribution(List<AvailableDistribution> distributions) {
        return distributions.stream()
                .map(AvailableDistribution::getVolume)
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    public List<UUID> getAllAvailableDistributionActIds() {
        return Stream.concat(availableHeadDistribution.stream(), availableTailDistribution.stream())
                .map(AvailableDistribution::getActId)
                .collect(Collectors.toList());
    }
}
