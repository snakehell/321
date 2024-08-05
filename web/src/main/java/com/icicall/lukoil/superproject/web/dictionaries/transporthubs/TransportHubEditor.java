package com.icicall.lukoil.superproject.web.dictionaries.transporthubs;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.common.web.transporthubs.TransportHubDto;
import com.icicall.lukoil.superproject.common.web.transporthubs.TransportHubUnitDto;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.util.ResourceBundle;
import java.util.UUID;

import static java.text.MessageFormat.format;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransportHubEditor implements EditorController<TransportHubDto> {
    final TransportHubService transportHubService;
    final ResourceBundle messagesBundle;

    @Getter
    TransportHubDto transportHub;

    @Override
    public void prepare(TransportHubDto transportHub) {
        this.transportHub = transportHub;
    }

    @Override
    public void save() {
        transportHubService.save(transportHub);
    }

    public void validate() {
        if (CollectionUtils.isEmpty(transportHub.getUnits())) {
            ToastAssistant.showError(format(messagesBundle.getString("needAtLeastOneTransportHubUnit")));
            Faces.validationFailed();
        }
    }

    public void removeTransportHubUnit(TransportHubUnitDto unit) {
        transportHub.getUnits().remove(unit);
    }

    public void createTransportHubUnit() {
        var unit = TransportHubUnitDto.builder()
                .id(UUID.randomUUID())
                .build();

        transportHub.getUnits().add(unit);
    }
}
