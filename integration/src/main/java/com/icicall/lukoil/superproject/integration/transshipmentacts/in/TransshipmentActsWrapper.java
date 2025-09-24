package com.icicall.lukoil.superproject.integration.transshipmentacts.in;

import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActsWrapper {
    Map<ActData, List<TransshipmentAct>> transshipmentActs = new HashMap<>();
    @Getter(AccessLevel.PACKAGE)
    List<TransshipmentAct> actsToDelete = new ArrayList<>();
    @Getter
    boolean deleted;

    public void add(@NonNull ActData actData, TransshipmentAct transshipmentAct) {
        transshipmentActs.computeIfAbsent(actData, a -> new ArrayList<>())
                .add(transshipmentAct);
    }

    public void addActsToDelete(Collection<TransshipmentAct> acts) {
        actsToDelete.clear();

        if (!CollectionUtils.isEmpty(acts)) {
            actsToDelete.addAll(acts);
        }
    }

    public Optional<TransshipmentAct> findFirst(@NonNull ActData actData) {
        return transshipmentActs.getOrDefault(actData, List.of())
                .stream()
                .findFirst();
    }

    public List<TransshipmentAct> findAll(@NonNull ActData actData) {
        return transshipmentActs.getOrDefault(actData, List.of());
    }

    public Collection<TransshipmentAct> getTransshipmentActs() {
        return transshipmentActs.values()
                .stream()
                .flatMap(List::stream)
                .toList();
    }
}
