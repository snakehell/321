package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import org.jooq.tools.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;

@Component
public class TransferStatusesFilterConverter implements WorkplaceFilterConverter<Collection<TransferStatus>> {

    private static final String DELIMITER = ",";

    @Override
    public String convertToRaw(Collection<TransferStatus> transferStatuses) {
        if (CollectionUtils.isEmpty(transferStatuses)) {
            return null;
        }

        return transferStatuses.stream()
                .map(Enum::name)
                .collect(Collectors.joining(DELIMITER));
    }

    @Override
    public Collection<TransferStatus> convertToValue(String raw) {
        if (StringUtils.isBlank(raw)) {
            return null;
        }

        return Arrays.stream(raw.split(DELIMITER))
                .map(TransferStatus::valueOf)
                .collect(Collectors.toList());
    }
}
