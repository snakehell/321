package com.icicall.lukoil.superproject.integration.reconciliations;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.application.reconciliations.ReconciliationService;
import com.icicall.lukoil.superproject.common.integration.reconciliations.ReconciliationActDto;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.domain.main.reconciliations.Reconciliation;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.inventoryacts.InventoryActDto;
import com.icicall.lukoil.superproject.integration.transshipmentacts.out.TransshipmentActDto;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ConvertReconciliationToReconciliationDtoStrategy implements
        ConvertEntityToRequestDtoStrategy<Reconciliation, ReconciliationDto> {
    ReconciliationService reconciliationService;
    ObjectMapper objectMapper;

    @Override
    public ReconciliationDto convert(Reconciliation reconciliation, ExportResult.Builder exportResult) {
        List<TransshipmentActDto> transshipmentActs = buildTransshipmentActs(reconciliation.getDate());

        List<InventoryActDto> inventoryActs = buildInventoryActs(reconciliation.getDate());

        return new ReconciliationDto(transshipmentActs, inventoryActs);
    }

    private List<TransshipmentActDto> buildTransshipmentActs(LocalDate reconciliationOnDate) {
        List<ReconciliationActDto> reconciliationActs =
                reconciliationService.findReconciliationActsOnDate(reconciliationOnDate, DataFlow.ACTS);

        if (CollectionUtils.isEmpty(reconciliationActs)) {
            return null;
        }
        return reconciliationActs.stream()
                .filter(a -> isValidStatus(a.getStatus()))
                .flatMap(a -> {
                    Collection<TransshipmentActDto> acts;
                    try {
                        acts = objectMapper.readValue(a.getSerializedBody(), new TypeReference<>(){});
                    } catch (JsonProcessingException e) {
                        throw new RuntimeException(e);
                    }

                    String docStatus = convertStatus(a.getStatus());
                    acts.forEach(act -> act.setDocStatus(docStatus));

                    return acts.stream();
                })
                .collect(Collectors.toList());
    }

    private List<InventoryActDto> buildInventoryActs(LocalDate reconciliationOnDate) {
        List<ReconciliationActDto> reconciliationActs =
                reconciliationService.findReconciliationActsOnDate(reconciliationOnDate, DataFlow.INVENTORY_ACTS);

        if (CollectionUtils.isEmpty(reconciliationActs)) {
            return null;
        }
        return reconciliationActs.stream()
                .filter(a -> isValidStatus(a.getStatus()))
                .map(a -> {
                    InventoryActDto act;
                    try {
                        act = objectMapper.readValue(a.getSerializedBody(), new TypeReference<>(){});
                    } catch (JsonProcessingException e) {
                        throw new RuntimeException(e);
                    }
                    act.setDocStatus(convertStatus(a.getStatus()));

                    return act;
                })
                .collect(Collectors.toList());
    }

    private boolean isValidStatus(TransferStatus status) {
        return status == TransferStatus.SUCCESS
                || status == TransferStatus.ERROR
                || status == TransferStatus.SENT;
    }

    private String convertStatus(TransferStatus status) {
        switch (status) {
            case SUCCESS:   return "0";
            case ERROR:     return "1";
            case SENT:      return "2";
            default:    throw new IllegalArgumentException("Unknown transfer status conversion: " + status);
        }
    }
}
