package com.icicall.lukoil.superproject.integration.counterparties;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExistedCounterpartySearchStrategy implements EntitySearchStrategy<CounterpartyDto, Counterparty> {
    CounterpartyService service;
    ResourceBundle messagesBundle;

    @Override
    public Counterparty findCorrespondingEntity(CounterpartyDto dto, Status.Builder<Counterparty> status) {
        Optional<Counterparty> counterparty = service.findByCode(dto.getCode());

        if (counterparty.isEmpty()) {
            status.addValidationError(CounterpartyDto.Fields.code,
                    format(messagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getCode()));
            return null;
        }

        return counterparty.get();
    }
}
