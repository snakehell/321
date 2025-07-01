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
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteNodeService {
    RouteNodes routeNodes;
    RouteNodeMapper mapper;

    public Optional<RouteNode> findByCode(String code) {
        return routeNodes.findByCode(code);
    }

    public Optional<RouteNode> findByCode(
            String code, ExternalEncodingDictionaryBelonging externalEncodingDictionaryBelonging) {
        return routeNodes.findByCode(code, externalEncodingDictionaryBelonging);
    }

    public Optional<RouteNode> findByKnote(@NonNull String knote) {
        return routeNodes.find(RouteNodeSearchCriteria
                .builder()
                .knote(knote)
                .build());
    }

    //TODO: refactor
    public Optional<RouteNodeDto> findDtoByCode(String code) {
        return routeNodes.findByCode(code)
                .map(mapper::mapToDto);
    }

    public Optional<RouteNodeDto> find(@NonNull RouteNodeSearchCriteria searchCriteria) {
        return routeNodes.find(searchCriteria)
                .map(mapper::mapToDto);
    }

    @Transactional
    public RouteNode save(RouteNode routeNode) {
        return routeNodes.add(routeNode);
    }

    @Transactional
    public RouteNode save(RouteNodeDto routeNode) {
        return routeNodes.add(mapper.mapToEntity(routeNode));
    }

    public List<RouteNodeDto> getAll(@NonNull RouteNodeSearchCriteria searchCriteria) {
        return routeNodes.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }

    public RouteNodeDto get(UUID id) {
        return mapper.mapToDto(routeNodes.get(id));
    }
}
