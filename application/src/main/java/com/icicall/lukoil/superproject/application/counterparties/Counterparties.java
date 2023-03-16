package com.icicall.lukoil.superproject.application.counterparties;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartySearchCriteria;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;

public interface Counterparties {

    Optional<Counterparty> findByCode(String code);

    Counterparty add(Counterparty counterparty);

    Collection<Counterparty> getAll(@NonNull CounterpartySearchCriteria searchCriteria);
}
