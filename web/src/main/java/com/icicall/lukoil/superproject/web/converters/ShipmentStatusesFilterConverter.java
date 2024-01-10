package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.web.cargomovement.ShipmentStatus;
import org.jooq.tools.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;

@Component
public class ShipmentStatusesFilterConverter implements WorkplaceFilterConverter<Collection<ShipmentStatus>> {

    private static final String DELIMITER = ",";

    @Override
    public String convertToRaw(Collection<ShipmentStatus> shipmentStatuses) {
        if (CollectionUtils.isEmpty(shipmentStatuses)) {
            return null;
        }

        return shipmentStatuses.stream()
                .map(Enum::name)
                .collect(Collectors.joining(DELIMITER));
    }

    @Override
    public Collection<ShipmentStatus> convertToValue(String raw) {
        if (StringUtils.isBlank(raw)) {
            return null;
        }

        return Arrays.stream(raw.split(DELIMITER))
                .map(ShipmentStatus::valueOf)
                .collect(Collectors.toList());
    }
}
