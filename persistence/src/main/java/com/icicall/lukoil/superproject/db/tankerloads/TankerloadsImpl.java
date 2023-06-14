package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.Tankerloads;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.List;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerloadsImpl implements Tankerloads {
    EntityManager entityManager;

    @Override
    public Tankerload get(@NonNull UUID id) {
        return entityManager.find(Tankerload.class, id);
    }

    @Override
    @Transactional
    public Tankerload add(Tankerload tankerload) {
        List<PlanBatch> planBatches = tankerload.getPlanBatches();

        tankerload.setPlanBatches(null);
        Tankerload savedTankerload = entityManager.merge(tankerload);

        planBatches.forEach(p -> {
            p.setTankerload(savedTankerload);
            entityManager.merge(p);
        });

        return entityManager.merge(tankerload);
    }
}
