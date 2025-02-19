package com.icicall.lukoil.superproject.common.web.portshipments;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.utils.LocalizedNameProvider;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

import java.io.Serializable;
import java.util.Comparator;
import java.util.UUID;

import static java.util.Comparator.nullsLast;

/**
 * Группирующий элемент в РМ "Отгрузки в портах"
 * В качестве группирующего элемента выступает порт номинации.
 */
@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PortShipmentGroupItem  implements Serializable, Identifiable<UUID>,
        Comparable<PortShipmentGroupItem>, LocalizedNameProvider {

    @EqualsAndHashCode.Include
    UUID id;
    String name;
    String englishName;

    @Override
    public int compareTo(@NonNull PortShipmentGroupItem other) {
        return Comparator.comparing(PortShipmentGroupItem::getEnglishName, nullsLast(Comparator.naturalOrder()))
                .thenComparing(PortShipmentGroupItem::getName, nullsLast(Comparator.naturalOrder()))
                .compare(this, other);
    }
}
