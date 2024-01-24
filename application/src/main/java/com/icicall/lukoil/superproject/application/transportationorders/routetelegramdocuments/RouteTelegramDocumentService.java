package com.icicall.lukoil.superproject.application.transportationorders.routetelegramdocuments;

import com.icicall.lukoil.superproject.domain.main.transportationorders.RouteTelegramDocument;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteTelegramDocumentService {
    RouteTelegramDocuments routeTelegramDocuments;

    @Transactional
    public RouteTelegramDocument save(RouteTelegramDocument routeTelegramDocument) {
        return routeTelegramDocuments.add(routeTelegramDocument);
    }

    @Transactional
    public void remove(RouteTelegramDocument routeTelegramDocument) {
        routeTelegramDocuments.remove(routeTelegramDocument);
    }
}
