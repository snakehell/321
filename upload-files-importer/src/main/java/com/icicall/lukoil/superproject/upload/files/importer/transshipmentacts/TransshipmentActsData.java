package com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts;

import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class TransshipmentActsData {
    @Getter
    final Collection<TransshipmentActData> transshipmentActData;
    final Map<UUID, UUID> transshipmentActDataMapping;
    final SavingTransshipmentActsData savingTransshipmentActs;
    final Collection<TransshipmentActsData> previousActsData;

    public TransshipmentActsData(Collection<TransshipmentActData> transshipmentActData,
                                 SavingTransshipmentActsData savingTransshipmentActs) {
        this(transshipmentActData, savingTransshipmentActs, Collections.emptyList());
    }

    public TransshipmentActsData(Collection<TransshipmentActData> transshipmentActData,
                                 SavingTransshipmentActsData savingTransshipmentActs,
                                 Collection<TransshipmentActsData> previousActsData) {
        this.transshipmentActData = transshipmentActData;
        this.savingTransshipmentActs = savingTransshipmentActs;
        this.previousActsData = previousActsData;
        transshipmentActDataMapping = new HashMap<>();
    }

    public boolean isPreviousActsDataExists(UUID id) {
        return !CollectionUtils.isEmpty(previousActsData)
                && previousActsData.stream()
                    .anyMatch(prev -> prev.containDto(id));
    }

    public Optional<TransshipmentAct> findPreviousAct(UUID id) {
        if (CollectionUtils.isEmpty(previousActsData)) {
            return Optional.empty();
        }
        return previousActsData.stream()
                .filter(prev -> prev.containDto(id))
                .findFirst()
                .map(data -> data.getTransshipmentAct(id));
    }

    public void failed(UUID id) {
        transshipmentActDataMapping.put(id, null);
    }

    public void addUpdatedAct(UUID id, TransshipmentAct transshipmentAct) {
        transshipmentActDataMapping.put(id, transshipmentAct.getId());
        savingTransshipmentActs.addAct(transshipmentAct);
    }

    private TransshipmentAct getTransshipmentAct(UUID id) {
        UUID actId = transshipmentActDataMapping.get(id);
        if (actId != null) {
            return savingTransshipmentActs.findAct(actId)
                    .orElse(null);
        }
        return null;
    }

    private boolean containDto(UUID id) {
        if (CollectionUtils.isEmpty(transshipmentActData)) {
            return false;
        }
        return transshipmentActDataMapping.containsKey(id);
    }
}
