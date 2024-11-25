package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PACKAGE)
@FieldDefaults(level = AccessLevel.PRIVATE)
class TransshipmentActsDataHolder {
    final Set<TransshipmentActDto> acts = new HashSet<>();

    @Getter
    @Setter
    boolean actsMatchInspectorPermissions = true;

    void addAct(TransshipmentActDto transshipmentAct) {
        if (transshipmentAct != null) {
            acts.removeIf(a -> Objects.equals(a.getId(), transshipmentAct.getId()));
            acts.add(transshipmentAct);
        }
    }

    void cleanActs() {
        acts.clear();
    }

    Collection<TransshipmentActDto> getActs() {
        return new ArrayList<>(acts);
    }

    Optional<TransshipmentActDto> findAct(@NonNull UUID actId) {
        return acts.stream()
                .filter(a -> Objects.equals(a.getId(), actId))
                .findFirst();
    }

    boolean isEmpty() {
        return acts.isEmpty();
    }
}
