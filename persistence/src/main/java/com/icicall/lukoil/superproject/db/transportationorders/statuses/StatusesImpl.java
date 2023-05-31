package com.icicall.lukoil.superproject.db.transportationorders.statuses;

import com.icicall.lukoil.superproject.application.transportationorders.statuses.Statuses;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.transportationorders.Status;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDER_STATUSES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StatusesImpl implements Statuses {
    Jooq jooq;

    @Override
    public Optional<Status> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(TRANSPORTATION_ORDER_STATUSES)
                .where(TRANSPORTATION_ORDER_STATUSES.CODE.equalIgnoreCase(code));

        return jooq.fetchOptional(query, Status.class);
    }

}
