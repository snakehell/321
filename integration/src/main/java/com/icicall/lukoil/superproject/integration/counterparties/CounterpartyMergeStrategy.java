package com.icicall.lukoil.superproject.integration.counterparties;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.countries.CountryService;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.counterparties.CounterpartyHistory;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.END_DATE_IS_BEFORE_START_DATE_IN_COUNTERPARTY_HISTORY;
import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.PERIODS_IN_DIFFERENT_HISTORIES_HAVE_INTERSECTIONS_OR_TIME_INTERVALS_BETWEEN_THEM;
import static java.time.Period.between;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CounterpartyMergeStrategy implements DtoMergeStrategy<CounterpartyDto, Counterparty> {
    CountryService countryService;
    ResourceBundle messagesBundle;

    @Override
    public void merge(CounterpartyDto dto, Counterparty entity, Status.Builder<Counterparty> status) {
        entity.setCode(dto.getCode());
        entity.setName(dto.getName());
        entity.setFullName(dto.getFullName());
        entity.setEnglishName(dto.getEnglishName());
        entity.setAddress(dto.getAddress());
        entity.setPostAddress(dto.getPostAddress());
        entity.setPhone(dto.getPhone());
        entity.setOkpo(dto.getOkpo());
        entity.setInn(dto.getInn());
        entity.setRailwayCode(dto.getRailwayCode());
        entity.setActive(isActive(dto.getActive()));
        entity.setHistories(buildHistories(dto.getHistories(), status));

        EntityUtils.setFieldValue(CounterpartyDto.Fields.countryCode,
                dto.getCountryCode(),
                countryService::findByCode,
                false,
                entity::setCountry,
                status,
                messagesBundle);
    }

    /**
     * Конвертирует признак активности приходящий из SCM для SUPER.
     */
    private boolean isActive(Boolean active) {
        return active == null || active;
    }

    private List<CounterpartyHistory> buildHistories(List<CounterpartyHistoryDto> dtos,
                                                     Status.Builder<Counterparty> status) {

        validateHistoriesPeriods(dtos, status);

        return dtos.stream()
                .map(dto -> {
                    CounterpartyHistory counterpartyHistory = new CounterpartyHistory();
                    Status.Message.Scope scope = Status.Message.Scope.object(dto.getStartDate().toString());

                    EntityUtils.setFieldValue(scope.getChild(CounterpartyHistoryDto.Fields.countryCode),
                            dto.getCountryCode(),
                            countryService::findByCode,
                            false,
                            counterpartyHistory::setCountry,
                            status,
                            messagesBundle);

                    counterpartyHistory.setEndDate(dto.getEndDate());
                    counterpartyHistory.setStartDate(dto.getStartDate());
                    counterpartyHistory.setName(dto.getName());
                    counterpartyHistory.setFullName(dto.getFullName());
                    counterpartyHistory.setEnglishName(dto.getEnglishName());
                    counterpartyHistory.setInn(dto.getInn());
                    counterpartyHistory.setOkpo(dto.getOkpo());
                    counterpartyHistory.setAddress(dto.getFullAddress());
                    counterpartyHistory.setPostAddress(dto.getPostAddress());
                    return counterpartyHistory;
                })
                .toList();
    }

    private void validateHistoriesPeriods(List<CounterpartyHistoryDto> dtos, Status.Builder<Counterparty> status) {

        dtos.forEach(history -> {

            if (history.getEndDate().isBefore(history.getStartDate())) {

                Status.Message.Scope scope = Status.Message.Scope.object(history.getStartDate().toString());
                status.addValidationError(scope, messagesBundle
                        .getString(END_DATE_IS_BEFORE_START_DATE_IN_COUNTERPARTY_HISTORY));
            }
        });

        dtos.sort(Comparator.comparing(CounterpartyHistoryDto::getStartDate));
        for (int i = 1; i < dtos.size(); i++) {
            CounterpartyHistoryDto previousHistory = dtos.get(i - 1);
            CounterpartyHistoryDto currentHistory = dtos.get(i);

            if ((currentHistory.getStartDate().isBefore(previousHistory.getEndDate())
                    || currentHistory.getStartDate().isEqual(previousHistory.getEndDate()))
                    || between(previousHistory.getEndDate(), currentHistory.getStartDate()).getDays() > 1) {

                Status.Message.Scope scope = Status.Message.Scope.object(currentHistory.getStartDate().toString());
                status.addValidationError(scope, messagesBundle
                        .getString(PERIODS_IN_DIFFERENT_HISTORIES_HAVE_INTERSECTIONS_OR_TIME_INTERVALS_BETWEEN_THEM));
                break;
            }
        }
    }
}
