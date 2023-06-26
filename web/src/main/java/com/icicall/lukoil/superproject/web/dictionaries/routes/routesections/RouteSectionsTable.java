package com.icicall.lukoil.superproject.web.dictionaries.routes.routesections;

import com.icicall.lukoil.superproject.common.web.routes.RouteDto;

import javax.el.MethodExpression;
import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

@FacesComponent(RouteSectionsTable.COMPONENT_TYPE)
public class RouteSectionsTable extends UINamingContainer {
    static final String COMPONENT_TYPE = "com.icicall.lukoil.superproject.web.components"
            + ".routes.routesections.RouteSectionsTable";

    public void init(RouteDto route) {
        initManager();
    }

    public void initManager() {
        getInitAction().invoke(getFacesContext().getELContext(), null);
    }

    public RouteDto getRoute() {
        return (RouteDto) getStateHelper().eval(PropertyKeys.ROUTE);
    }

    public void setRoute(RouteDto route) {
        getAttributes().put(String.valueOf(PropertyKeys.ROUTE), route);
        getStateHelper().put(PropertyKeys.ROUTE, route);
    }

    private MethodExpression getInitAction() {
        return (MethodExpression) getAttributes().get("initAction");
    }

    private enum PropertyKeys {
        ROUTE
    }
}
