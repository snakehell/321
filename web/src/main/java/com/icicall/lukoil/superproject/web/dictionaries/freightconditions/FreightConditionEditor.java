package com.icicall.lukoil.superproject.web.dictionaries.freightconditions;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.freightconditions.FreightConditionsService;
import com.icicall.lukoil.superproject.common.web.freightconditions.FreightConditionDto;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Messages;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FreightConditionEditor implements EditorController<FreightConditionDto> {

    final FreightConditionsService service;
    final ResourceBundle messagesBundle;

    @Getter
    FreightConditionDto freightCondition;

    @Override
    public void prepare(FreightConditionDto freightCondition) {
        this.freightCondition = freightCondition;
    }

    @Override
    public void save() {
        RequestResult<FreightConditionDto> result = service.save(freightCondition);

        if (result.isFailure()) {
            val messages = Objects.requireNonNullElse(result.getMessages(), List.<String>of())
                    .stream()
                    .filter(StringUtils::hasText)
                    .collect(Collectors.joining(LINE_BREAK));

            ToastAssistant.showError(messagesBundle.getString(messages));
            Messages.addGlobalError(messages);
        }
    }
}
