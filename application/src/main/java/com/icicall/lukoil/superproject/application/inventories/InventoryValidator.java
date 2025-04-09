package com.icicall.lukoil.superproject.application.inventories;

import com.icicall.lukoil.superproject.application.transshipmentacts.DraftTransshipmentActsFindQuery;
import com.icicall.lukoil.superproject.common.utils.RequestStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryValidatorHolder;
import com.icicall.lukoil.superproject.common.web.inventories.ShortageAllocationDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.text.MessageFormat;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.getDateFormatter;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryValidator {

    DraftTransshipmentActsFindQuery draftTransshipmentActsFindQuery;
    InventoryLinkedTransshipmentActPositionsQuery linkedTransshipmentActPositionsQuery;

    public RequestStatus validate(@NonNull InventoryValidatorHolder validatorHolder) {
        RequestStatus.RequestStatusBuilder requestStatusBuilder = RequestStatus.builder();
        InventoryDto inventory = validatorHolder.getInventory();
        ResourceBundle validationBundle = validatorHolder.getValidationBundle();

        if (inventory.getApprovalStatus() == ApprovalStatus.APPROVED) {
            String transferringValidationResult = validatePreviousActsTransferring(validatorHolder);
            if (!StringUtils.isBlank(transferringValidationResult)) {

                String message = MessageFormat.format(
                        validationBundle.getString("previousDocumentsHaveNotBeenExported"),
                        transferringValidationResult);

                return requestStatusBuilder.buildFailure(message);
            }
        }

        String linkedTransshipmentActPositionsValidationResult = validateLinkedTransshipmentActPositions(inventory);
        if (!StringUtils.isBlank(linkedTransshipmentActPositionsValidationResult)) {
            String message = validationBundle.getString(linkedTransshipmentActPositionsValidationResult);

            return requestStatusBuilder.buildFailure(message);
        }

        return requestStatusBuilder.buildSuccess();
    }

    private String validatePreviousActsTransferring(InventoryValidatorHolder validatorHolder) {
        Set<UUID> ids = validatorHolder.getInventory().getPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .flatMap(p -> p.getShortageAllocations().stream())
                .map(ShortageAllocationDto::getTransshipmentActPosition)
                .map(TransshipmentActPositionDto::getTransshipmentAct)
                .map(TransshipmentActDto::getId)
                .collect(Collectors.toSet());

        if (ids.isEmpty()) {
            return null;
        }

        ResourceBundle bundle = validatorHolder.getValidationBundle();
        String result = draftTransshipmentActsFindQuery.perform(ids)
                .stream()
                .map(a -> MessageFormat.format(bundle.getString("numberFromDateFormat"),
                        a.getNumber(), a.getDate().format(getDateFormatter())))
                .distinct()
                .collect(Collectors.joining(", "));

        return !StringUtils.isBlank(result)
                ? bundle.getString("transshipmentActs") + " - " + result
                : null;
    }

    private String validateLinkedTransshipmentActPositions(InventoryDto inventory) {
        boolean isPresentRecentlyDeletedPosition = inventory.getPositions()
                .stream()
                .anyMatch(InventoryPositionDto::isRecentlyDeleted);

        if (!isPresentRecentlyDeletedPosition) {
            return null;
        }

        val positionsIds = inventory.getPositions()
                .stream()
                .map(InventoryPositionDto::getId)
                .toList();

        return !CollectionUtils.isEmpty(positionsIds)
                && linkedTransshipmentActPositionsQuery.perform(positionsIds)
                    ? "unableToDeleteRecordThereAreRelatedDocuments"
                    : null;
    }
}
