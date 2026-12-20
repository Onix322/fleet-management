package com.onix322.app.draft.resource.model.dao;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.onix322.app.draft.resource.model.DraftReportAbstract;
import com.onix322.app.report.resource.model.impl.dao.ReportInspection;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Data
@Entity
@Table(name = "draft_report_inspection")
public class DraftReportInspection extends DraftReportAbstract {

    @OneToMany(
            mappedBy = "draft",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.EAGER
    )
    @JsonIgnoreProperties("draft")
    private List<DraftInspectionImage> images;

    @OneToOne(mappedBy = "draft", fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonIgnore
    private ReportInspection report;
}
