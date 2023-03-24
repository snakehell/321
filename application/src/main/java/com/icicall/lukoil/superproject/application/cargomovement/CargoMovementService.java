package com.icicall.lukoil.superproject.application.cargomovement;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.TransferStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CargoMovementService {
    private static List<CargoMovementReportDto> dtos = Collections.emptyList();

    @PostConstruct
    private void init() {
        CargoMovementReportDto dto1 = CargoMovementReportDto.builder()
                .id(UUID.randomUUID())
                .transferStatus(TransferStatus.SUCCESS)
                .shipmentConditionName("Трубопровод")
                .number("АКТ Б/Н")
                .date(LocalDate.parse("2022-12-17"))
                .mtrName("Топливо дизельное ЕВРО зимнее")
                .operation(Operation.RECEIPT)
                .volume(BigDecimal.valueOf(400))
                .vehicleNumber("ТС AM0759-4/A7534B-4")
                .operationPointName("ОСТ.ПУНКТ71КМ")
                .shipmentPointName("НЕФ-ПАС.")
                .destinationPointName("ТЕСОВКА")
                .manufacturerName("ЮНЭРГО СЕРВИС ООО")
                .build();

        CargoMovementReportDto dto2 = CargoMovementReportDto.builder()
                .id(UUID.randomUUID())
                .transferStatus(TransferStatus.FAILURE)
                .shipmentConditionName("Ж/д транспорт")
                .number("47/06/04")
                .date(LocalDate.parse("2022-12-10"))
                .mtrName("М04-02 ИТР-2абж Нефть ПРО")
                .operation(Operation.DISPATCH)
                .volume(BigDecimal.valueOf(500))
                .vehicleNumber("65083248")
                .operationPointName("КАМЕШКОВО")
                .shipmentPointName("Разъезд №4")
                .destinationPointName("п. Даммам")
                .manufacturerName("ХТК ООО")
                .build();

        dtos = List.of(dto1, dto2);
    }

    public List<CargoMovementReportDto> getReports(@NotNull CargoMovementSearchCriteria cargoMovementSearchCriteria) {
        return dtos;
    }

    public TransshipmentActDto copy(UUID id) {
        return TransshipmentActDto.builder()
                .id(UUID.randomUUID())
                .operation(Operation.RECEIPT)
                .build();
    }

    public TransshipmentActDto get(UUID id) {
        return TransshipmentActDto.builder()
                .id(UUID.randomUUID())
                .operation(Operation.RECEIPT)
                .cargoType(CargoType.OIL)
                .build();
    }
}
