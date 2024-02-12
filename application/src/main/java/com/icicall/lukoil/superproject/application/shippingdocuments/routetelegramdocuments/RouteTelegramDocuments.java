package com.icicall.lukoil.superproject.application.shippingdocuments.routetelegramdocuments;

import com.icicall.lukoil.superproject.domain.main.shippingdocuments.RouteTelegramDocument;

public interface RouteTelegramDocuments {

    RouteTelegramDocument add(RouteTelegramDocument routeTelegramDocument);

    void remove(RouteTelegramDocument routeTelegramDocument);
}
