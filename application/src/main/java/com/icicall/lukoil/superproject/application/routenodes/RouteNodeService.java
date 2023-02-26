package com.icicall.lukoil.superproject.application.routenodes;

import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteNodeService {
    RouteNodes resources;

    public Optional<RouteNode> findByCode(String code) {
        return resources.findByCode(code);
    }

    @Transactional
    public RouteNode save(RouteNode routeNode) {
        return resources.add(routeNode);
    }
}
