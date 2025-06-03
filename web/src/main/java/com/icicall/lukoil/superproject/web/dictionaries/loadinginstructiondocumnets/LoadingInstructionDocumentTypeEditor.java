package com.icicall.lukoil.superproject.web.dictionaries.loadinginstructiondocumnets;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.tankerloads.LoadingInstructionDocumentTypeService;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentTypeDto;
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

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoadingInstructionDocumentTypeEditor implements EditorController<LoadingInstructionDocumentTypeDto> {
    final LoadingInstructionDocumentTypeService service;
    final ResourceBundle messagesBundle;

    @Getter
    LoadingInstructionDocumentTypeDto loadingInstructionDocumentType;

    @Override
    public void prepare(LoadingInstructionDocumentTypeDto dto) {
        this.loadingInstructionDocumentType = dto;
    }

    @Override
    public void save() {
        RequestResult<LoadingInstructionDocumentTypeDto> result = service.save(loadingInstructionDocumentType);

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
