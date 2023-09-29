package com.icicall.lukoil.superproject.application.unloadpoints;

import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.unloadpoints.UnloadPoint;

import java.util.List;

public interface UnloadPoints {
    List<UnloadPoint> getAll(UnloadPointSearchCriteria searchCriteria);

    UnloadPoint add(UnloadPoint unloadPoint);

    boolean isExists(String destination);
}
