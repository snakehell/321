package com.icicall.lukoil.superproject.application.counterparties;

import com.icicall.lukoil.superproject.domain.counterparties.Counterparty;

import java.util.Optional;

public interface Counterparties {

    Optional<Counterparty> findByCode(String code);

    Counterparty add(Counterparty counterparty);
}
