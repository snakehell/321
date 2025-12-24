package com.icicall.lukoil.superproject.db.oildensitymassconversiontables;

import com.icicall.lukoil.superproject.application.oildensitymassconversiontables.OilDensityMassConversionTables;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.oildensitymassconversiontables.OilDensityMassConversionTable;
import com.icicall.lukoil.superproject.domain.main.oildensitymassconversiontables.OilDensityMassConversionTablePosition;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.OIL_DENSITY_MASS_CONVERSION_TABLES;
import static com.icicall.lukoil.superproject.db.Tables.OIL_DENSITY_MASS_CONVERSION_TABLE_POSITIONS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OilDensityMassConversionTablesImpl implements OilDensityMassConversionTables {
    Jooq jooq;

    @Override
    public List<OilDensityMassConversionTable> getAll() {
        val query = jooq.create()
                .selectFrom(OIL_DENSITY_MASS_CONVERSION_TABLES);

        return jooq.fetch(query, OilDensityMassConversionTable.class);
    }

    @Override
    public Optional<OilDensityMassConversionTablePosition> findPosition(@NonNull String code,
                                                                       @NonNull BigDecimal density20) {
        val query = jooq.create()
                .select()
                .from(OIL_DENSITY_MASS_CONVERSION_TABLE_POSITIONS)
                .join(OIL_DENSITY_MASS_CONVERSION_TABLES)
                .on(OIL_DENSITY_MASS_CONVERSION_TABLE_POSITIONS.OIL_DENSITY_MASS_CONVERSION_TABLE_ID
                        .eq(OIL_DENSITY_MASS_CONVERSION_TABLES.ID))
                .where(OIL_DENSITY_MASS_CONVERSION_TABLES.CODE.eq(code)
                        .and(OIL_DENSITY_MASS_CONVERSION_TABLE_POSITIONS.DENSITY_20.eq(density20)));

        return jooq.fetchOptional(query, OilDensityMassConversionTablePosition.class);
    }
}
