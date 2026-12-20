package com.onix322.app.report.resource.model.impl.dao;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.onix322.app.draft.resource.model.dao.DraftReportInspection;
import com.onix322.app.report.resource.model.ReportAbstract;
import com.onix322.app.vehicle.resource.model.impl.VehicleAbstract;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity
public class ReportInspection extends ReportAbstract {

    @ManyToOne
    @JoinColumn(name = "vehicle_id", referencedColumnName = "id", nullable = false)
    @JsonIgnoreProperties("inspectionReports")
    private VehicleAbstract vehicle;

    @OneToOne(cascade = CascadeType.ALL, optional = false)
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private DraftReportInspection draft;

}
