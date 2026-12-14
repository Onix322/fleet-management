package com.onix322.app.draft.resource.model.dto;

import com.onix322.app.draft.util.DraftStatus;
import com.onix322.app.vehicle.util.OperationalStatus;
import com.onix322.app.vehicle.util.OwnershipType;
import lombok.*;

import java.sql.Date;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DraftVanGetDto {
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
    private DraftStatus draftStatus;
    private Instant createdAt;
    private List<DraftImageDto> images;
}
