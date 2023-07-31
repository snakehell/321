package com.icicall.lukoil.superproject.db.customcargodeclarations.types;

import com.icicall.lukoil.superproject.application.customcargodeclarations.types.CustomDeclarationTypes;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.customcargodeclarations.CustomDeclarationType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.CUSTOM_DECLARATION_TYPES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomDeclarationTypeImpl implements CustomDeclarationTypes {
    Jooq jooq;

    @Override
    public Optional<CustomDeclarationType> findByCode(@NonNull String code) {
        val query = jooq.create()
                .selectFrom(CUSTOM_DECLARATION_TYPES)
                .where(CUSTOM_DECLARATION_TYPES.CODE.eq(code));


        return jooq.fetchOptional(query, CustomDeclarationType.class);
    }
}
