package com.icicall.lukoil.superproject.integration.planbatches;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Партнер.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PartnerDto {
    /**
     * Код роли партнера.
     */
    String role;

    /**
     * Код бизнес-партнера (код КССС).
     */
    String code;
}
