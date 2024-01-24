package com.icicall.lukoil.superproject.application.transportationorders.routetelegramdocuments;

import com.icicall.lukoil.superproject.domain.main.transportationorders.RouteTelegramDocument;

public interface RouteTelegramDocuments {

    RouteTelegramDocument add(RouteTelegramDocument routeTelegramDocument);

    void remove(RouteTelegramDocument routeTelegramDocument);
}
