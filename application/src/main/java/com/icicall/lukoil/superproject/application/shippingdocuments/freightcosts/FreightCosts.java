package com.icicall.lukoil.superproject.application.shippingdocuments.freightcosts;

import com.icicall.lukoil.superproject.domain.main.shippingdocuments.FreightCost;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface FreightCosts {

    Collection<FreightCost> findBy(@NonNull UUID shippingDocumentId);

    Optional<FreightCost> findByServicePaymentId(@NonNull UUID servicePaymentId);

    FreightCost add(FreightCost freightCost);

    void remove(FreightCost freightCost);

    boolean checkFreightCostsExternalLinkedDocumentsExist(UUID shippingDocumentId, boolean onlyHeaders);

    boolean isFreightCostsExists(@NonNull UUID shippingDocumentId);
}
