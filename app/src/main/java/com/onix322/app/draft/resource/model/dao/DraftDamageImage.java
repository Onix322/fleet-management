package com.onix322.app.draft.resource.model.dao;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.onix322.app.image.resource.model.ImageAbstract;
import com.onix322.app.image.util.InspectionPerimeter;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "draft_damage_image")
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DraftDamageImage extends ImageAbstract {

    @Column(name = "inspection_perimeter", nullable = false)
    @Enumerated(EnumType.STRING)
    private InspectionPerimeter inspectionPerimeter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "draft_id", referencedColumnName = "id", nullable = false)
    @JsonIgnoreProperties("images")
    private DraftReportDamage draft;
}
