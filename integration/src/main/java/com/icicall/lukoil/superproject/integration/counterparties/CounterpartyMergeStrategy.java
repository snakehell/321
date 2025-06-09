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

import java.util.List;
import java.util.ResourceBundle;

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
}
