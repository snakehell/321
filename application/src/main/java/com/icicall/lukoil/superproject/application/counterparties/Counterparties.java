package com.icicall.lukoil.superproject.application.counterparties;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartySearchCriteria;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface Counterparties {

    Optional<Counterparty> findByCode(String code);

    Optional<Counterparty> findByCode(String code,
                                      ExternalEncodingDictionaryBelonging externalEncodingDictionaryBelonging);

    Counterparty add(Counterparty counterparty);

    Counterparty get(UUID id);

    Collection<Counterparty> getAll(@NonNull CounterpartySearchCriteria searchCriteria);
}
