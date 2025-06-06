package com.icicall.lukoil.superproject.web.riverloads;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.web.riverloads.RiverloadSearchCriteria;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadCommentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RiverloadEditor implements EditorController<TankerloadDto> {
    final TankerloadService tankerloadService;
    final ResourceBundle messagesBundle;

    @Getter
    TankerloadDto riverload;

    @Getter
    TankerloadCommentDto note;

    @Override
    public void prepare(TankerloadDto riverload) {
        this.riverload = riverload;
        note = riverload.getTankerloadComments()
                .stream()
                .findFirst()
                .orElseGet(TankerloadCommentDto::new);
    }

    @Override
    public void save() {
        RiverloadSearchCriteria searchCriteria = RiverloadSearchCriteria.builder()
                .riverloadId(riverload.getId())
                .portId(extractField(riverload.getDeparturePoint(), RouteNodeDto::getId))
                .berths(List.of(riverload.getBerth()))
                .shippingDate(riverload.getShippingDate())
                .tankerId(extractField(riverload.getTanker(), TankerDto::getId))
                .shipmentConditionId(extractField(riverload.getShipmentCondition(), ShipmentConditionDto::getId))
                .build();
        if (tankerloadService.isTankerAssignmentConflict(searchCriteria)) {
            ToastAssistant.showInfo(messagesBundle.getString("anotherTankerHasAlreadyBeenAssigned"));
        }

        riverload.getTankerloadComments().clear();
        if (note.getComment() != null) {
            riverload.getTankerloadComments().add(note);
        }

        YearMonth shippingDate = YearMonth.from(riverload.getShippingDate());
        riverload.setPlanBatchSince(shippingDate);
        riverload.setPlanBatchTill(shippingDate);
        tankerloadService.saveRiverload(riverload);
    }

    public BigDecimal getPlannedNetLoadingMass() {
        if (riverload == null) {
            return BigDecimal.ZERO;
        }

        return riverload.getTankerloadPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .map(TankerloadPositionDto::getNetVolume)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void createEmptyRelatedShipment() {
        TankerloadPositionDto relatedShipment = TankerloadPositionDto.builder()
                .id(UUID.randomUUID())
                .tankerload(riverload)
                .copyOrNew(true)
                .build();
        riverload.getTankerloadPositions().add(relatedShipment);
    }

    public void removeRelatedShipment(TankerloadPositionDto relatedShipment) {
        if (relatedShipment.isCopyOrNew()) {
            riverload.getTankerloadPositions().remove(relatedShipment);
        } else {
            relatedShipment.setDeleted(true);
        }
    }
}
