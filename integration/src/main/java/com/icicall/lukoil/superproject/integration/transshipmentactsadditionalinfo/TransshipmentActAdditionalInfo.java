package com.icicall.lukoil.superproject.integration.transshipmentactsadditionalinfo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collection;
import java.util.UUID;

/**
 * Дополнительные документы к акту слива, отгрузки и перевалки (СУПер).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransshipmentActAdditionalInfo {
    /**
     * Уникальный идентификатор акта слива, отгрузки и перевалки.
     */
    UUID actId;

    /**
     * Список документов к акту.
     */
    Collection<Document> documents;
}
