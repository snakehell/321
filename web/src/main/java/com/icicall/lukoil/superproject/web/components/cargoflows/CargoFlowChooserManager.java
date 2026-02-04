package com.icicall.lukoil.superproject.web.components.cargoflows;

import com.icicall.lukoil.superproject.application.cargoflows.CargoFlowService;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowSearchCriteria;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Messages;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CargoFlowChooserManager {
    CargoFlowService service;
    ResourceBundle messagesBundle;

    public List<CargoFlowDto> search(@NonNull CargoFlowSearchCriteria searchCriteria) {
        String producerName = searchCriteria.getProducerNameTemplate();
        String departurePointName = searchCriteria.getDeparturePointNameTemplate();
        String destinationPoint = searchCriteria.getDestinationPointNameTemplate();
        String salesPlaceName = searchCriteria.getSalesPlaceNameTemplate();

        if ((!StringUtils.hasText(producerName) || producerName.length() < 3)
                && (!StringUtils.hasText(departurePointName) || departurePointName.length() < 3)
                && (!StringUtils.hasText(destinationPoint) || destinationPoint.length() < 3)
                && (!StringUtils.hasText(salesPlaceName) || salesPlaceName.length() < 3)
                && searchCriteria.getSalesPlaceId() == null
                && searchCriteria.getProducerId() == null) {

            String message = messagesBundle.getString("needAtLeastThreeSymbolForSearch");
            ToastAssistant.showError(message);
            Messages.addGlobalError(message);
            return Collections.emptyList();
        }

        return service.getAll(searchCriteria);
    }
}
