package com.icicall.lukoil.superproject.web.inventories;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.utils.RequestStatus;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryValidatorHolder;
import com.icicall.lukoil.superproject.web.utils.AmountUtils;
import com.icicall.lukoil.superproject.web.utils.DocumentInfoNamingHelper;
import com.icicall.lukoil.superproject.web.utils.EditableData;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Faces;
import org.omnifaces.util.Messages;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.UUID;

import static java.text.MessageFormat.format;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InventoryEditor implements EditorController<EditableData<InventoryDto, InventoryPositionDto>> {
    final InventoryService inventoryService;
    final CounterpartyService counterpartyService;
    final ResourceBundle messagesBundle;
    final ResourceBundle validationBundle;
    final InventoryPositionEditor positionEditor;
    final DocumentInfoNamingHelper documentInfoNamingHelper;

    /**
     * Поле хранит статус на момент открытия редактора.
     */
    ApprovalStatus previousStatus;

    @Getter
    InventoryDto inventory;

    @Override
    public void prepare(EditableData<InventoryDto, InventoryPositionDto> inventoryData) {
        inventory = inventoryData.getEntity();
        inventory.sortPositions();
        previousStatus = inventory.getApprovalStatus();

        positionEditor.close();
        inventoryData.attemptPositionSelection(inventory.getPositions(),
                position -> {
                    positionEditor.prepare(position, isApproved());
                    positionEditor.open();
                },
                () -> ToastAssistant.showError(messagesBundle.getString("positionRecordNotFound")));
    }

    @Override
    public void save() {
        InventoryValidatorHolder validatorHolder = new InventoryValidatorHolder(inventory,
                validationBundle,
                documentInfoNamingHelper::getName);
        RequestStatus result = inventoryService.save(validatorHolder);

        if (result.isFailure()) {
            val message = Objects.requireNonNullElse(result.getMessage(), "");
            ToastAssistant.showError(message);
            Messages.addGlobalError(message);
        }
    }

    public BigDecimal getPositionQuantity(InventoryPositionDto position) {
        return AmountUtils.getVolumeByUomKsssCode(position.getAmount(), KsssCodeConstants.Uom.TON);
    }

    public InventoryPositionDto createPosition() {
        CounterpartyDto resourceOwner =
                counterpartyService.getByCode(KsssCodeConstants.Counterparties.LUKOIL_COUNTERPARTY_CODE);

        return InventoryPositionDto.builder()
                .id(UUID.randomUUID())
                .inventory(inventory)
                .resourceOwner(resourceOwner)
                .recentlyAdded(true)
                .build();
    }

    public void removePosition(InventoryPositionDto position) {
        if (inventory.getId() == null || position.isRecentlyAdded()) {
            inventory.getPositions().remove(position);
            return;
        }

        position.setDeleted(true);
        position.setRecentlyDeleted(true);
    }

    public boolean isApproved() {
        return previousStatus == ApprovalStatus.APPROVED;
    }

    public void validate() {
        if (positionEditor.isOpened()) {
            ToastAssistant.showError(messagesBundle.getString("savePositionBeforeParent"));
            Faces.validationFailed();
        }

        if (isEmptyPositions()) {
            ToastAssistant.showError(format(messagesBundle.getString("needAtLeastOnePositionInDocument")));
            Faces.validationFailed();
        }
    }

    private boolean isEmptyPositions() {
        return inventory.getPositions().isEmpty();
    }
}
