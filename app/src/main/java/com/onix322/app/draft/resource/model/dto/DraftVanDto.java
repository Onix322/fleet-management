package com.onix322.app.draft.resource.model.dto;

import com.onix322.app.vehicle.util.OperationalStatus;
import com.onix322.app.vehicle.util.OwnershipType;
import lombok.*;

import java.sql.Date;

@Builder
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Data
public class DraftVanDto {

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
}
