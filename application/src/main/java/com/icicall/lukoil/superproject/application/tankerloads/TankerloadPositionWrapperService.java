package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionWrapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerloadPositionWrapperService {

    TankerloadService tankerloadService;

    public List<TankerloadPositionWrapper> wrapPositions(List<TankerloadPositionDto> positions) {
        List<TankerloadPositionWrapper> positionsWrapper = new ArrayList<>();

        positions.forEach(p -> positionsWrapper.add(new TankerloadPositionWrapper(p,
                !p.isDeleted() && !tankerloadService.hasLinkedTransshipmentActPositions(p.getId()), false)));

        return positionsWrapper;
    }
}
