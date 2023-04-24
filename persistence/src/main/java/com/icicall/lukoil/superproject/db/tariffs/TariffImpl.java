package com.icicall.lukoil.superproject.db.tariffs;

import com.icicall.lukoil.superproject.application.tariffs.Tariffs;
import com.icicall.lukoil.superproject.domain.main.tariffs.Tariff;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.UUID;

@Component
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TariffImpl implements Tariffs {
    EntityManager em;

    @Override
    public Tariff get(@NonNull UUID id) {
        return em.find(Tariff.class, id);
    }

    @Override
    @Transactional
    public Tariff add(Tariff tariff) {
        return em.merge(tariff);
    }
}
