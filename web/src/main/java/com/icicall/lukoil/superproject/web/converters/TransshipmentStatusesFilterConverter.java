package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.web.cargomovement.TransshipmentStatus;
import org.jooq.tools.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;

@Component
public class TransshipmentStatusesFilterConverter implements WorkplaceFilterConverter<Collection<TransshipmentStatus>> {

    private static final String DELIMITER = ",";

    @Override
    public String convertToRaw(Collection<TransshipmentStatus> transshipmentStatuses) {
        if (CollectionUtils.isEmpty(transshipmentStatuses)) {
            return null;
        }

        return transshipmentStatuses.stream()
                .map(Enum::name)
                .collect(Collectors.joining(DELIMITER));
    }

    @Override
    public Collection<TransshipmentStatus> convertToValue(String raw) {
        if (StringUtils.isBlank(raw)) {
            return null;
        }

        return Arrays.stream(raw.split(DELIMITER))
                .map(TransshipmentStatus::valueOf)
                .collect(Collectors.toList());
    }
}
