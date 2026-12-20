package com.onix322.app.draft.resource.model.dto;

import com.onix322.app.draft.util.DraftStatus;
import lombok.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DraftReportGetDto {
    private UUID id;
    private String title;
    private String description;
    private String status;
    private UUID vehicleId;
    private DraftStatus draftStatus;
    private Instant createdAt;
    private List<DraftImageDto> images;
}
