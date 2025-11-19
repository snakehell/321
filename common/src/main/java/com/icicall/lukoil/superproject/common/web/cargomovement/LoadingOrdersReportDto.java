package com.icicall.lukoil.superproject.common.web.cargomovement;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class LoadingOrdersReportDto implements Serializable {
    List<DocumentInfo> loadingOrdersInfo;
    LocalDate minOrderDate;
    LocalDate maxOrderDate;
}
