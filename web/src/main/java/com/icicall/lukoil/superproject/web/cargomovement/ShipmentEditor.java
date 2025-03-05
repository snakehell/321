package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.common.web.enums.SalesMarket;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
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

import static com.icicall.ideal.idealfaces.el.Functions.getEnumDescriptionFromBundle;
import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ShipmentEditor implements EditorController<ShipmentDto> {
    final ShipmentService service;
    final ResourceBundle messagesBundle;
    final ResourceBundle enumsBundle;

    @Getter
    ShipmentDto shipment;

    @Getter
    boolean hasLinkedDocuments;

    @Override
    public void prepare(ShipmentDto shipment) {
        this.shipment = shipment;
        hasLinkedDocuments = service.hasLinkedTransshipmentActPositions(shipment.getId());
    }

    @Override
    public void save() {
        RequestResult<Shipment> result = service.save(shipment);

        if (result.isFailure()) {
            val messages = Objects.requireNonNullElse(result.getMessages(), List.<String>of())
                    .stream()
                    .filter(StringUtils::hasText)
                    .collect(Collectors.joining(LINE_BREAK));
            ToastAssistant.showError(messagesBundle.getString(messages));
            Messages.addGlobalError(messages);
        }
    }

    public String getSalesMarket() {
        if (shipment == null) {
            return null;
        }

        SalesMarket salesMarket = shipment.getSalesMarket();

        return salesMarket == null
                ? null
                : getEnumDescriptionFromBundle(enumsBundle, salesMarket);
    }
}
