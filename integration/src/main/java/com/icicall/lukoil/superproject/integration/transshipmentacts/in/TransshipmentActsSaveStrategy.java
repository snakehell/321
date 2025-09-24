package com.icicall.lukoil.superproject.integration.transshipmentacts.in;

import com.icicall.ideal.integrator.importer.api.EntitySaveStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActMapper;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.domain.main.EntityCodeType;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActsSaveStrategy implements EntitySaveStrategy<TransshipmentActsWrapper> {
    TransshipmentActMapper mapper;
    TransshipmentActService service;
    ResourceBundle messagesBundle;

    @Override
    public Optional<TransshipmentActsWrapper> save(TransshipmentActsWrapper entity,
                                                   Status.Builder<TransshipmentActsWrapper> status) {
        for (TransshipmentAct act : entity.getTransshipmentActs()) {
            TransshipmentActDto actDto = mapper.mapToDto(act);

            if (entity.isDeleted()) {
                actDto.getPositions().forEach(p -> p.setDeleted(true));

                if (service.hasLinkedDocuments(actDto.getId())) {
                    String fieldName = format(messagesBundle.getString("transshipmentActData"),
                            act.getNumber(),
                            act.getDate(),
                            ", id " + act.getId().toString());
                    status.addValidationError(
                            fieldName, messagesBundle.getString("unableToDeleteActWithLinkedDocument"));
                    continue;
                }
            }

            //TODO: get rid company code
            RequestResult<TransshipmentActDto> requestResult =
                    service.save(actDto, KsssCodeConstants.Counterparties.LUKOIL_COUNTERPARTY_CODE);
            if (requestResult.isFailure()) {
                String message = requestResult.getMessages()
                        .stream()
                        .filter(StringUtils::hasText)
                        .map(messagesBundle::getString)
                        .collect(Collectors.joining("; "));
                String fieldName = format(messagesBundle.getString("transshipmentActData"),
                        act.getNumber(),
                        act.getDate(),
                        ", id " + act.getId().toString());
                status.addValidationError(fieldName, message);
            } else {
                act.getPositions()
                        .stream()
                        .map(p -> p.getCode(EntityCodeType.LTSM))
                        .filter(Objects::nonNull)
                        .forEach(service::save);
            }
        }

        if (!entity.getActsToDelete().isEmpty()) {
            for (TransshipmentAct act : entity.getActsToDelete()) {
                if (service.hasLinkedDocuments(act.getId())) {
                    String fieldName = format(messagesBundle.getString("transshipmentActData"),
                            act.getNumber(),
                            act.getDate(),
                            ", id " + act.getId().toString());
                    status.addValidationError(
                            fieldName, messagesBundle.getString("unableToDeleteActWithLinkedDocument"));
                    continue;
                }

                TransshipmentActDto actDto = mapper.mapToDto(act);
                actDto.getPositions().forEach(p -> p.setDeleted(true));

                RequestResult<TransshipmentActDto> requestResult =
                        service.save(actDto, KsssCodeConstants.Counterparties.LUKOIL_COUNTERPARTY_CODE);
                if (requestResult.isFailure()) {
                    String message = requestResult.getMessages()
                            .stream()
                            .filter(StringUtils::hasText)
                            .map(messagesBundle::getString)
                            .collect(Collectors.joining("; "));
                    String fieldName = format(messagesBundle.getString("transshipmentActData"),
                            act.getNumber(),
                            act.getDate(),
                            ", id " + act.getId().toString());
                    status.addValidationError(fieldName, message);
                }
            }
        }

        return Optional.empty();
    }
}
