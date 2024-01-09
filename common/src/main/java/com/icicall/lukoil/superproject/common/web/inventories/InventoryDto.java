package com.icicall.lukoil.superproject.common.web.inventories;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.isNumeric;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InventoryDto implements Serializable, Identifiable<UUID>, ExportEntity {
    @EqualsAndHashCode.Include
    UUID id;
    String number;
    LocalDate date;
    RouteNodeDto transshipmentPoint;
    @Builder.Default
    ApprovalStatus approvalStatus = ApprovalStatus.DRAFT;
    Instant approvalStatusTimestamp;
    Instant lastChangeTimestamp;
    @Builder.Default
    List<InventoryPositionDto> positions = new ArrayList<>();

    @Override
    public String getEntityId() {
        return id == null
                ? null
                : String.valueOf(id);
    }

    @Override
    public Instant getEntityIntegrationVersion() {
        return approvalStatusTimestamp;
    }

    /**
     * Данный метод сортировки предназначен для строк, которые содержат числовые значения,
     * входящие в диапазон Integer (-2 147 483 648 до 2 147 483 647).
     */
    public void sortPositions() {
        if (!positions.isEmpty()) {
            positions.sort((p1, p2) -> {
                String number1 = p1.getNumber();
                String number2 = p2.getNumber();

                if (!isNumeric(number1) && !isNumeric(number2)) {
                    return number1.compareTo(number2);
                }
                if (isNumeric(number1) && isNumeric(number2)) {
                    return Integer.valueOf(number1).compareTo(Integer.valueOf(number2));
                }
                return isNumeric(number1) ? -1 : 1;
            });
        }
    }
}
