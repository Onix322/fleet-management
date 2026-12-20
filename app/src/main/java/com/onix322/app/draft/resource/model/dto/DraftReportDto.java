package com.onix322.app.draft.resource.model.dto;

import lombok.*;

import java.util.UUID;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DraftReportDto {
    private String title;
    private String description;
    private String status;
    private UUID vehicleId;
}
