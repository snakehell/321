package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.TankerloadPositions;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerloadPositionsImpl implements TankerloadPositions {

    EntityManager entityManager;

    @Override
    @Transactional
    public TankerloadPosition add(TankerloadPosition tankerload) {
        return entityManager.merge(tankerload);
    }

    @Override
    @Transactional
    public void remove(@NonNull UUID id) {
        val entity = entityManager.find(TankerloadPosition.class, id);

        if (entity == null) {
            return;
        }

        entityManager.remove(entity);
    }
}
