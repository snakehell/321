package com.icicall.lukoil.superproject.db.tariffs;

import com.icicall.lukoil.superproject.application.tariffs.TariffsReportQuery;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffReportDto;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffReportSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
import com.icicall.lukoil.superproject.db.converters.UnitConverter;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Record;
import org.jooq.Table;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.CURRENCIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.tables.TariffSections.TARIFF_SECTIONS;
import static com.icicall.lukoil.superproject.db.tables.Tariffs.TARIFFS;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TariffsReportQueryImpl implements TariffsReportQuery {
    Jooq jooq;

    @Override
    public List<TariffReportDto> perform(TariffReportSearchCriteria searchCriteria) {
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        val unitConverter = new UnitConverter();
        val cargoTypeConverter = new CargoTypeConverter();

        var query = jooq.create()
                .withRecursive(availableMtrClasses)
                .select(TARIFFS.ID,
                        TARIFF_SECTIONS.ID,
                        TARIFF_SECTIONS.NAME,
                        TARIFF_SECTIONS.CODE,
                        COUNTERPARTIES.ID,
                        COUNTERPARTIES.NAME,
                        MATERIAL_TECHNICAL_RESOURCES.ID,
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        TARIFFS.START_DATE,
                        availableMtrClasses.field(CARGO_TYPE),
                        TARIFFS.PRICE,
                        CURRENCIES.NAME,
                        TARIFFS.UNIT,
                        TARIFF_SECTIONS.ACTIVE,
                        TARIFFS.MANUALLY)
                .from(TARIFF_SECTIONS)
                .join(TARIFFS).on(TARIFFS.TARIFF_SECTION_ID.eq(TARIFF_SECTIONS.ID))
                .join(COUNTERPARTIES).on(COUNTERPARTIES.ID.eq(TARIFF_SECTIONS.SERVICE_PROVIDER_ID))
                .join(MATERIAL_TECHNICAL_RESOURCES).on(MATERIAL_TECHNICAL_RESOURCES.ID.eq(TARIFFS.SERVICE_TYPE_ID))
                .leftJoin(CURRENCIES).on(CURRENCIES.ID.eq(TARIFFS.CURRENCY_ID))
                .join(availableMtrClasses).on(availableMtrClasses.field(CODE)
                        .eq(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE))
                .where(buildCondition(searchCriteria, availableMtrClasses));

        return query.fetch(r -> TariffReportDto.builder()
                .tariffId(r.get(TARIFFS.ID))
                .tariffSectionId(r.get(TARIFF_SECTIONS.ID))
                .name(r.get(TARIFF_SECTIONS.NAME))
                .code(r.get(TARIFF_SECTIONS.CODE))
                .serviceProviderId(r.get(COUNTERPARTIES.ID))
                .serviceProviderName(r.get(COUNTERPARTIES.NAME))
                .serviceTypeId(r.get(MATERIAL_TECHNICAL_RESOURCES.ID))
                .serviceTypeName(r.get(MATERIAL_TECHNICAL_RESOURCES.NAME))
                .startDate(r.get(TARIFFS.START_DATE))
                .cargoType(r.get(availableMtrClasses.field(CARGO_TYPE), cargoTypeConverter))
                .price(r.get(TARIFFS.PRICE))
                .currency(r.get(CURRENCIES.NAME))
                .unit(r.get(TARIFFS.UNIT, unitConverter))
                .active(r.get(TARIFF_SECTIONS.ACTIVE))
                .manually(r.get(TARIFFS.MANUALLY))
                .build());
    }

    private Condition buildCondition(TariffReportSearchCriteria searchCriteria,
                                     Table<? extends Record> availableMtrClasses) {
        Condition condition = DSL.noCondition();

        if (searchCriteria.getCargoType() != null) {
            condition =
                    condition.and(availableMtrClasses.field(CARGO_TYPE).eq(searchCriteria.getCargoType().name()));
        }

        if (searchCriteria.getSinceDate() != null) {
            condition = condition.and(TARIFFS.START_DATE.ge(searchCriteria.getSinceDate()));
        }

        if (searchCriteria.getTillDate() != null) {
            condition = condition.and(TARIFFS.START_DATE.le(searchCriteria.getTillDate()));
        }

        if (StringUtils.hasText(searchCriteria.getTariffSectionTemplate())) {
            val tariffSectionName = QueryUtils.getPatternToLikeCondition(searchCriteria.getTariffSectionTemplate());
            condition = condition.and(TARIFF_SECTIONS.NAME.likeIgnoreCase(tariffSectionName));
        }

        if (searchCriteria.getServiceProvider() != null) {
            condition = condition.and(COUNTERPARTIES.ID.eq(searchCriteria.getServiceProvider().getId()));
        }

        if (searchCriteria.getActive() != null) {
            condition = condition.and(TARIFF_SECTIONS.ACTIVE.eq(searchCriteria.getActive()));
        }

        return condition;
    }
}
