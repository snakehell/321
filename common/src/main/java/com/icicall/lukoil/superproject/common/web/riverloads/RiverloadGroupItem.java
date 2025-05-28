package com.icicall.lukoil.superproject.common.web.riverloads;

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
 * Группирующий элемент в РМ "Речные номинации"
 * В качестве группирующего элемента выступает пара - порт номинации, причал номинации.
 */
@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class RiverloadGroupItem  implements Serializable, Comparable<RiverloadGroupItem>, LocalizedNameProvider {

    @EqualsAndHashCode.Include
    UUID id;
    String name;
    String englishName;
    @EqualsAndHashCode.Include
    String berth;

    @Override
    public int compareTo(@NonNull RiverloadGroupItem other) {
        return Comparator.comparing(RiverloadGroupItem::getName, nullsLast(Comparator.naturalOrder()))
                .thenComparing(RiverloadGroupItem::getEnglishName, nullsLast(Comparator.naturalOrder()))
                .thenComparing(RiverloadGroupItem::getBerth, nullsLast(Comparator.naturalOrder()))
                .compare(this, other);
    }
}
