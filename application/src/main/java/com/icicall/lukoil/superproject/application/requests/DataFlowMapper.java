package com.icicall.lukoil.superproject.application.requests;

import com.icicall.lukoil.superproject.domain.main.requests.DataFlow;
import org.mapstruct.Mapper;

@Mapper
public interface DataFlowMapper {
    DataFlow getEnum(com.icicall.lukoil.superproject.common.integration.requests.DataFlow dataFlow);
}
