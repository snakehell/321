package com.icicall.lukoil.superproject.common.web.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TransshipmentActDto implements Comparable<TransshipmentActDto> {
    @EqualsAndHashCode.Include
    UUID id;
    String number;
    LocalDate date;
    Operation operation;
    String transshipmentPointName;
    String destinationPointName;
    String shipmentConditionName;

    boolean chosen = false;

    @Override
    public int compareTo(TransshipmentActDto o) {
        int comparing = Objects.compare(o.date, date, nullsLast(naturalOrder()));

        if (comparing == 0) {
            comparing = Objects.compare(transshipmentPointName,
                    o.transshipmentPointName,
                    nullsLast(String::compareToIgnoreCase));
        }
        if (comparing == 0) {
            comparing = Objects.compare(o.operation, operation, nullsLast(naturalOrder()));
        }
        if (comparing == 0) {
            comparing = Objects.compare(number, o.number, nullsLast(String::compareToIgnoreCase));
        }
        if (comparing == 0) {
            comparing = Objects.compare(id, o.id, nullsLast(naturalOrder()));
        }

        return comparing;
    }
}
