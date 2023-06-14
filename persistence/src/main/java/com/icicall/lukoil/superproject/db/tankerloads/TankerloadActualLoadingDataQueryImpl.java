package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.TankerloadActualLoadingDataQuery;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadActualLoadingDataDto;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.LOADING_DATE;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.SHIPPED_VOLUME;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.buildActualLoadingDataJoin;
import static org.jooq.impl.DSL.inline;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerloadActualLoadingDataQueryImpl implements TankerloadActualLoadingDataQuery {
    Jooq jooq;

    @Override
    public Optional<TankerloadActualLoadingDataDto> getActualLoadingData(@NonNull UUID tankerloadId) {
        val actualLoadingData = buildActualLoadingDataJoin(inline(tankerloadId));

        return jooq.create()
                .fetchOptional(actualLoadingData)
                .map(r -> {
                    LocalDate actualLoadingDate = r.get(actualLoadingData.field(LOADING_DATE));

                    LoadingStatus loadingStatus = actualLoadingDate == null
                            ? LoadingStatus.AWAITING
                            : LoadingStatus.LOADED;

                    return TankerloadActualLoadingDataDto.builder()
                            .actualLoadingDate(actualLoadingDate)
                            .shippedVolume(r.get(actualLoadingData.field(SHIPPED_VOLUME)))
                            .loadingStatus(loadingStatus)
                            .build();
                });
    }
}
