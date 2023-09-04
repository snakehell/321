package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.NotifyParties;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.tankerloads.NotifyParty;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.NOTIFY_PARTIES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotifyPartiesImpl implements NotifyParties {

    Jooq jooq;

    @Override
    public List<NotifyParty> getAll() {
        var query = jooq.create()
                .select()
                .from(NOTIFY_PARTIES);
        return jooq.fetch(query, NotifyParty.class);
    }
}
