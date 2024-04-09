package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.web.enums.TransneftParticipation;
import org.springframework.stereotype.Component;

@Component
public class TransneftParticipationFilterConverter implements WorkplaceFilterConverter<TransneftParticipation> {

    @Override
    public String convertToRaw(TransneftParticipation type) {
        return type != null
                ? type.name()
                : null;
    }

    @Override
    public TransneftParticipation convertToValue(String name) {
        return name != null
                ? TransneftParticipation.valueOf(name)
                : null;
    }
}
