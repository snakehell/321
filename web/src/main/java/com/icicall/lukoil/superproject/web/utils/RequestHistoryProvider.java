package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RequestHistoryProvider {
    TransshipmentActService transshipmentActService;

    //TODO: transfer here other methods to get statuses
    public Collection<RequestHistory> getTransshipmentActRequestHistory(UUID transshipmentActId) {
        if (transshipmentActId != null) {
            return transshipmentActService.getTransshipmentActRequestHistory(transshipmentActId);
        }

        return Collections.emptyList();
    }

    public Collection<RequestHistory> getAdditionalDocumentsRequestHistory(UUID transshipmentActId) {
        if (transshipmentActId != null) {
            return transshipmentActService.getAdditionalDocumentsRequestHistory(transshipmentActId);
        }

        return Collections.emptyList();
    }
}
