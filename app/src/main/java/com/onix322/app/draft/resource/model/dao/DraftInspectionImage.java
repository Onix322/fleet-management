package com.onix322.app.draft.resource.model.dao;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.onix322.app.image.resource.model.ImageAbstract;
import com.onix322.app.image.util.InspectionPerimeter;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "draft_inspection_image",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_draft_inspection_image_perimeter",
                columnNames = {"draft_id", "inspection_perimeter"})
)
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DraftInspectionImage extends ImageAbstract {

    @Column(name = "inspection_perimeter", nullable = false)
    @Enumerated(EnumType.STRING)
    private InspectionPerimeter inspectionPerimeter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "draft_id", referencedColumnName = "id", nullable = false)
    @JsonIgnoreProperties("images")
    private DraftReportInspection draft;
}
