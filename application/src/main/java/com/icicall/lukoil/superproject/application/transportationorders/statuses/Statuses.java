package com.icicall.lukoil.superproject.application.transportationorders.statuses;

import com.icicall.lukoil.superproject.domain.main.transportationorders.Status;

import java.util.Optional;

public interface Statuses {

    Optional<Status> findByCode(String code);
}
