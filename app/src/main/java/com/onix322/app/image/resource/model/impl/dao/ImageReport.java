package com.onix322.app.image.resource.model.impl.dao;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.onix322.app.image.resource.model.ImageAbstract;
import com.onix322.app.image.util.InspectionPerimeter;
import com.onix322.app.report.resource.model.ReportAbstract;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@Entity
public class ImageReport extends ImageAbstract {

    @Column(name = "inspection_perimeter")
    @Enumerated(EnumType.STRING)
    private InspectionPerimeter inspectionPerimeter;

    @ManyToOne
    @JoinColumn(name = "report_id", referencedColumnName = "id")
    @JsonIgnoreProperties("images")
    private ReportAbstract report;
}
