package com.onix322.app.vehicle.resource.model.impl.dto;

import com.onix322.app.image.resource.model.impl.dto.ImageSummaryDto;
import com.onix322.app.vehicle.util.OperationalStatus;
import com.onix322.app.vehicle.util.OwnershipType;
import lombok.*;

import java.sql.Date;
import java.util.List;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
public class VehicleMotorizedDto {
    private UUID id;
    private String vin;
    private Date lastPTI;
    private String licensePlate;
    private String brand;
    private String model;
    private Date constructionYear;
    private OwnershipType ownType;
    private Date registrationDate;
    private Long totalMileage;
    private OperationalStatus operationalStatus;
    private List<ImageSummaryDto> images;
}
