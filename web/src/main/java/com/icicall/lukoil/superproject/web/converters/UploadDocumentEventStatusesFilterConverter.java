package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;

@Component
public class UploadDocumentEventStatusesFilterConverter
        implements WorkplaceFilterConverter<Collection<UploadDocumentEventStatus>> {
    private final String delimiter = ",";

    @Override
    public String convertToRaw(Collection<UploadDocumentEventStatus> uploadDocumentEventStatuses) {
        if (CollectionUtils.isEmpty(uploadDocumentEventStatuses)) {
            return null;
        }

        return uploadDocumentEventStatuses.stream()
                .map(Enum::name)
                .collect(Collectors.joining(delimiter));
    }

    @Override
    public Collection<UploadDocumentEventStatus> convertToValue(String raw) {
        if (!StringUtils.hasText(raw)) {
            return null;
        }

        return Arrays.stream(raw.split(delimiter))
                .map(UploadDocumentEventStatus::valueOf)
                .collect(Collectors.toList());
    }
}
