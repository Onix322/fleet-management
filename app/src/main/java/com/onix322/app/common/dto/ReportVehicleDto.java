package com.onix322.app.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Builder
@Getter
public class ReportVehicleDto {
    private UUID vehicleId;
    private Long totalMileage;
    private String licensePlate;
    private String vin;
}
