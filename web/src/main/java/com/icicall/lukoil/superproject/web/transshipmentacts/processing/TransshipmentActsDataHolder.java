package com.icicall.lukoil.superproject.web.transshipmentacts.processing;

import com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransshipmentActsDataHolder {
    final Operation operation;
    final Set<TransshipmentAct> acts;

    private TransshipmentActsDataHolder(Operation operation) {
        this.operation = operation;
        acts = new HashSet<>();
    }

    public void addAct(TransshipmentAct transshipmentAct) {
        if (transshipmentAct != null) {
            acts.removeIf(a -> Objects.equals(a.getId(), transshipmentAct.getId()));
            acts.add(transshipmentAct);
        }
    }

    public Collection<TransshipmentAct> getActs() {
        return new ArrayList<>(acts);
    }

    public Optional<TransshipmentAct> findAct(@NonNull UUID actId) {
        if (CollectionUtils.isEmpty(acts)) {
            return Optional.empty();
        }
        return acts.stream()
                .filter(a -> Objects.equals(a.getId(), actId))
                .findFirst();
    }

    public TransshipmentAct createEntity() {
        return new TransshipmentAct(operation);
    }

    public static TransshipmentActsDataHolder of(Operation operation) {
        return new TransshipmentActsDataHolder(operation);
    }

    public boolean isEmpty() {
        return acts.isEmpty();
    }
}
