package com.icicall.lukoil.superproject.application.routenodes;

import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteNodeService {
    RouteNodes resources;
    RouteNodeMapper mapper;

    public Optional<RouteNode> findByCode(String code) {
        return resources.findByCode(code);
    }

    public Optional<RouteNode> findByCode(
            String code, ExternalEncodingDictionaryBelonging externalEncodingDictionaryBelonging) {
        return resources.findByCode(code, externalEncodingDictionaryBelonging);
    }

    @Transactional
    public RouteNode save(RouteNode routeNode) {
        return resources.add(routeNode);
    }

    public List<RouteNodeDto> getAll(@NonNull RouteNodeSearchCriteria searchCriteria) {
        return resources.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }
}
