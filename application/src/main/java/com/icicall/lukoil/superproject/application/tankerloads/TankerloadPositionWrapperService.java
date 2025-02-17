package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionWrapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerloadPositionWrapperService {

    TankerloadService tankerloadService;

    public List<TankerloadPositionWrapper> wrapPositions(List<TankerloadPositionDto> positions) {
        List<TankerloadPositionWrapper> positionsWrapper = new ArrayList<>();

        List<UUID> tankerloadPositionIds = positions.stream()
                .map(TankerloadPositionDto::getId)
                .collect(Collectors.toList());

        val positionIdsWithLinkedTransshipmentActPositions =
                tankerloadService.getTankerloadPositionIdsWithLinkedTransshipmentActPositions(tankerloadPositionIds);

        positions.forEach(p -> {
            boolean canBeDeleted = !p.isDeleted()
                    && !positionIdsWithLinkedTransshipmentActPositions.contains(p.getId());

            positionsWrapper.add(new TankerloadPositionWrapper(p,
                    canBeDeleted,
                    canBeDeleted && p.getLoadingInstruction() == null,
                    false));
        });

        return positionsWrapper;
    }
}
