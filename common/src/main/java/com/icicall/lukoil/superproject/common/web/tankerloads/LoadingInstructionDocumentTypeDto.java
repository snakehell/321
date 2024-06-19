package com.icicall.lukoil.superproject.common.web.tankerloads;

import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoadingInstructionDocumentTypeDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    @Builder.Default
    UUID id = UUID.randomUUID();
    String name;
    Short defaultOrdinalNumber;
    String defaultCopiesNumber;
    String defaultOriginalsNumber;
    boolean binding;
    boolean visible;

    /**
     * Поле для отрисовки корзины.
     * Используется в модуле web.
     */
    boolean used;
}
