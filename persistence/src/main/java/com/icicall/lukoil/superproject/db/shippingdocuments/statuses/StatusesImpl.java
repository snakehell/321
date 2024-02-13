package com.icicall.lukoil.superproject.db.shippingdocuments.statuses;

import com.icicall.lukoil.superproject.application.shippingdocuments.statuses.Statuses;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.Status;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENT_STATUSES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StatusesImpl implements Statuses {
    Jooq jooq;

    @Override
    public Optional<Status> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(SHIPPING_DOCUMENT_STATUSES)
                .where(SHIPPING_DOCUMENT_STATUSES.CODE.equalIgnoreCase(code));

        return jooq.fetchOptional(query, Status.class);
    }

}
