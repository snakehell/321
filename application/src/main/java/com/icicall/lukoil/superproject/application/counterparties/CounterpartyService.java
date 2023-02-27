package com.icicall.lukoil.superproject.application.counterparties;

import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CounterpartyService {
    Counterparties counterparties;

    public Optional<Counterparty> findByCode(String code) {
        return counterparties.findByCode(code);
    }

    @Transactional
    public Counterparty save(Counterparty counterparty) {
        return counterparties.add(counterparty);
    }
}
