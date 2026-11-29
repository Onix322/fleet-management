package com.onix322.app.vehicle.resource.model.impl.dto;

import com.onix322.app.details.resource.model.imp.dto.VehicleDetailsDto;
import com.onix322.app.image.resource.model.impl.dto.ImageProfileDto;
import com.onix322.app.vehicle.util.OperationalStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Date;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VanPageDto {
    private UUID id;
    private String licensePlate;
    private String vin;
    private OperationalStatus status;
    private VehicleDetailsDto details;
    private Date lastPTI;
    private List<ImageProfileDto> profileImages;
}
