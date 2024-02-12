package com.icicall.lukoil.superproject.application.shippingdocuments.statuses;

import com.icicall.lukoil.superproject.domain.main.shippingdocuments.Status;

import java.util.Optional;

public interface Statuses {

    Optional<Status> findByCode(String code);
}
