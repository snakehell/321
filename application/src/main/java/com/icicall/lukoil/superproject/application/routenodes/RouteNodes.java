package com.icicall.lukoil.superproject.application.routenodes;

import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;

import java.util.Optional;

public interface RouteNodes {

    Optional<RouteNode> findByCode(String code);

    RouteNode add(RouteNode routeNode);
}
