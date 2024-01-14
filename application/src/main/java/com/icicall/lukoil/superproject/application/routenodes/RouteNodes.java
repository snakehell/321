package com.icicall.lukoil.superproject.application.routenodes;

import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface RouteNodes {

    Optional<RouteNode> findByCode(String code);

    Optional<RouteNode> findByCode(
            String code, ExternalEncodingDictionaryBelonging externalEncodingDictionaryBelonging);

    Optional<RouteNode> find(@NonNull RouteNodeSearchCriteria searchCriteria);

    RouteNode add(RouteNode routeNode);

    Collection<RouteNode> getAll(@NonNull RouteNodeSearchCriteria searchCriteria);

    RouteNode get(UUID id);
}
