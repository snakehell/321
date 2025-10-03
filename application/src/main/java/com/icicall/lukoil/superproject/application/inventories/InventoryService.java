package com.icicall.lukoil.superproject.application.inventories;

import com.icicall.lukoil.superproject.application.requests.IntegrationRequestHistoryQuery;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.requests.IntegrationResponseProcessableCheckQuery;
import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.utils.RequestStatus;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDataDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryReportDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySearchCriteria;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySurplusBalanceDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySurplusBalanceSearchCriteria;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryValidatorHolder;
import com.icicall.lukoil.superproject.common.web.inventories.ShortageAllocationDto;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.inventories.Inventory;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryPosition;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestResponse;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Slf4j
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryService {
    Inventories inventories;
    InventoriesReportQuery inventoriesReportQuery;
    RequestedEntitiesFindQuery<Inventory> requestedEntitiesFindQuery;
    IntegrationResponseProcessableCheckQuery<Inventory> integrationResponseProcessableCheckQuery;
    InventoryPositionsFindQuery inventoryPositionsFindQuery;
    InventoryMapper mapper;
    IntegrationRequestService integrationRequestService;
    IntegrationRequestHistoryQuery<Inventory> integrationRequestHistoryQuery;
    InventorySurplusBalanceQuery inventorySurplusBalanceQuery;
    ShortageAllocations shortageAllocations;
    ShortageAllocationMapper shortageAllocationMapper;
    InventoryValidator validator;
    InventoryLinkedTransshipmentActPositionsQuery linkedTransshipmentActPositionsQuery;

    public List<InventoryReportDto> getReports(@NonNull InventorySearchCriteria searchCriteria) {
        return inventoriesReportQuery.perform(searchCriteria);
    }

    public InventoryDto get(@NonNull UUID id) {
        return mapper.mapToDto(inventories.get(id));
    }

    public List<InventoryDto> getInventories(@NotNull InventorySearchCriteria searchCriteria) {
        return inventories.getInventories(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public List<DocumentInfo> getDocumentInfo(@NotNull InventorySearchCriteria searchCriteria) {
        return inventories.getDocumentInfo(searchCriteria);
    }

    @Transactional
    public RequestStatus save(@NonNull InventoryValidatorHolder validatorHolder) {
        InventoryDto inventoryDto = validatorHolder.getInventory();

        RequestStatus result = validator.validate(validatorHolder);

        if (result.isFailure()) {
            return result;
        }

        Approval currentApproval = inventoryDto.getId() == null
                ? null
                : inventories.get(inventoryDto.getId()).getApproval();

        if (currentApproval == null
                || currentApproval.getStatus() == null
                || isStatusChanged(currentApproval.getStatus(), inventoryDto.getApprovalStatus())) {
            Instant currentTimestamp = Instant.now();
            inventoryDto.setApprovalStatusTimestamp(currentTimestamp);
        }

        InventoryDto saved = mapper.mapToDto(inventories.add(mapper.mapToEntity(inventoryDto)));

        if (inventoryDto.getApprovalStatus() == ApprovalStatus.APPROVED
                && (currentApproval == null || currentApproval.getStatus() == Approval.Status.DRAFT)) {
            exportInventory(saved);
        }

        return RequestStatus.builder().buildSuccess();
    }

    private Inventory save(Inventory inventory) {
        return inventories.add(inventory);
    }

    private void exportInventory(@NotNull InventoryDto inventory) {
        integrationRequestService.post(DataFlow.INVENTORY_ACTS, inventory, InventoryIntegrationRequestStatus::new);
    }

    //TODO: code duplication, refactor
    private boolean isStatusChanged(Approval.Status currentStatus, ApprovalStatus changed) {
        return (currentStatus == Approval.Status.DRAFT && changed != ApprovalStatus.DRAFT)
                || (currentStatus == Approval.Status.APPROVED && changed != ApprovalStatus.APPROVED);
    }

    public Optional<Inventory> getRequestedEntity(@NonNull UUID integrationRequestId) {
        return getRequestedEntities(integrationRequestId).stream()
                .findFirst();
    }

    public Collection<Inventory> getRequestedEntities(@NonNull UUID integrationRequestId) {
        return requestedEntitiesFindQuery.perform(integrationRequestId);
    }

    public Collection<RequestHistory> getInventoryRequestHistory(@NotNull UUID id) {
        Collection<String> positionIds = inventories.get(id)
                .getPositions()
                .stream()
                .map(InventoryPosition::getId)
                .map(UUID::toString)
                .collect(Collectors.toList());
        return integrationRequestHistoryQuery.perform(id.toString(), positionIds, DataFlow.INVENTORY_ACTS);
    }

    @Transactional
    public void updateExternalCode(UUID positionId, String externalCode) {
        //TODO: check message order
        InventoryPosition position = inventories.getPosition(positionId);
        position.setExternalCode(externalCode);
        inventories.add(position);
    }

    public boolean isIntegrationRequestResponseProcessable(IntegrationRequest integrationRequest,
                                                           IntegrationRequestResponse response) {
        return integrationResponseProcessableCheckQuery.perform(
                integrationRequest, response.getEntityId(), response.getMessageTimestamp());
    }

    public Inventory getInventoryFor(@NonNull String positionId) {
        return inventories.findInventoryBy(positionId)
                .orElseThrow(() -> new NoSuchElementException("Unknown inventory position id " + positionId));
    }

    public List<InventoryPositionDataDto> getInventoryPositionsForChooser(
            @NonNull InventorySearchCriteria searchCriteria) {
        return inventoryPositionsFindQuery.perform(searchCriteria);
    }

    @Transactional
    public RequestStatus markDeleted(@NonNull UUID id) {
        Inventory inventory = inventories.get(id);

        if (inventory.getApproval().getStatus() != Approval.Status.DRAFT) {
            return RequestStatus.builder().buildFailure("needToTransferDocumentToDraftStatus");
        }

        val deletablePositionIds = inventory.getPositions()
                .stream()
                .map(InventoryPosition::getId)
                .toList();

        if (linkedTransshipmentActPositionsQuery.perform(deletablePositionIds)) {
            return RequestStatus.builder()
                    .failure()
                    .withMessage("unableToDeleteLinkedDocument", List.of(inventory.getNumber()))
                    .build();
        }

        if (!hasNonDeletedPositions(inventory)) {
            return RequestStatus.builder().buildFailure("selectedRecordHasAlreadyBeenDeleted");
        }

        inventory.getPositions()
                .forEach(p -> p.setDeleted(true));

        save(inventory);
        return RequestStatus.builder().buildSuccess();
    }

    /**
     * Метод проверяет, что у Акта инвентаризации есть хотя бы одна неудаленная позиция.
     * @param  inventory Акт инвентаризации.
     * @return true - если была найдена хотя бы одна неудаленная позиция <br>
     *         иначе false
     */
    private boolean hasNonDeletedPositions(Inventory inventory) {
        return inventory.getPositions()
                .stream()
                .anyMatch(p -> !p.isDeleted());
    }

    public Collection<InventorySurplusBalanceDto> getInventorySurplusBalance(
            @NonNull InventorySurplusBalanceSearchCriteria searchCriteria) {

        return inventorySurplusBalanceQuery.perform(searchCriteria);
    }

    public Collection<ShortageAllocationDto> getAllocationsByTransshipmentActPositionIds(
            @NonNull Collection<UUID> positionIds) {

        return shortageAllocations.getAllocationsByTransshipmentActPositionIds(positionIds)
                .stream()
                .map(shortageAllocationMapper::mapToDto)
                .collect(Collectors.toList());
    }

    public Collection<InventoryPositionDataDto> getDeletedInventoryPositions(@NonNull Collection<UUID> ids) {
        return inventories.getDeletedInventoryPositions(ids);
    }

    @Transactional
    public void requestExternalLinkedDocuments(@NotNull Collection<UUID> inventoriesIds) {
        try {
            val entities = inventoriesIds.stream()
                    .map(entityId ->
                            new ExportEntity() {
                                @Override
                                public String getEntityId() {
                                    return String.valueOf(entityId);
                                }

                                @Override
                                public Instant getEntityIntegrationVersion() {
                                    return null;
                                }
                            }
                    ).toList();
            integrationRequestService.post(DataFlow.INVENTORY_EXTERNAL_LINKED_DOCUMENTS_REQUEST,
                    entities,
                    InventoryIntegrationRequestStatus::new);
        } catch (Exception e) {
            log.error("Failed to post integration request of inventories with ids = " + inventoriesIds, e);
        }
    }
}
