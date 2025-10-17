package com.icicall.lukoil.superproject.common.web.supplychains;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.DocumentInfoImpl;
import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.UUID;

/**
 * Группирующий элемент цепочки поставок.
 * В качестве группирующего элемента выступает первичный объем в цепочке: отгрузка/излишек.
 */
@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ChainGroupDto implements Serializable, Identifiable<UUID>, Comparable<ChainGroupDto> {
    @EqualsAndHashCode.Include
    UUID id;
    ChainGroupOperation chainGroupOperation;
    String number;
    String documentNumber;
    LocalDate documentDate;
    String contractNumber;
    String refineryName;
    UUID mtrId;
    String mtrName;

    boolean selected;

    @Override
    public int compareTo(@NonNull ChainGroupDto other) {
        return Comparator.comparing(ChainGroupDto::getDocumentDate, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(ChainGroupDto::getDocumentNumber, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(ChainGroupDto::getNumber, Comparator.nullsLast(Comparator.naturalOrder()))
                .compare(this, other);
    }

    public DocumentInfo getDocumentInfo() {
        return new DocumentInfoImpl(documentNumber, documentDate);
    }
}
