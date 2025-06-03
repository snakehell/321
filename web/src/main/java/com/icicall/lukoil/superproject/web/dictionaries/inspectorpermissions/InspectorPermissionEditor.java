package com.icicall.lukoil.superproject.web.dictionaries.inspectorpermissions;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.inspectorpermissions.InspectorPermissionsService;
import com.icicall.lukoil.superproject.common.web.inspectorpermissions.InspectorPermissionDto;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Faces;
import org.omnifaces.util.Messages;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;
import static java.text.MessageFormat.format;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InspectorPermissionEditor implements EditorController<InspectorPermissionDto> {
    final InspectorPermissionsService inspectorPermissionsService;
    final ResourceBundle messagesBundle;

    @Getter
    InspectorPermissionDto inspectorPermission;

    @Override
    public void prepare(InspectorPermissionDto inspectorPermission) {
        this.inspectorPermission = inspectorPermission;
    }

    @Override
    public void save() {
        RequestResult<InspectorPermissionDto> result = inspectorPermissionsService.save(inspectorPermission);

        if (result.isFailure()) {
            val messages = Objects.requireNonNullElse(result.getMessages(), List.<String>of())
                    .stream()
                    .filter(StringUtils::hasText)
                    .collect(Collectors.joining(LINE_BREAK));

            ToastAssistant.showError(messagesBundle.getString(messages));
            Messages.addGlobalError(messages);
        }
    }

    public void validate() {
        if (inspectorPermission.getValidityPeriodTill() != null
                && inspectorPermission.getValidityPeriodTill().isBefore(inspectorPermission.getValidityPeriodSince())) {
            ToastAssistant.showError(format(messagesBundle.getString("invalidValidityPeriodDate")));
            Faces.validationFailed();
        }
    }
}
