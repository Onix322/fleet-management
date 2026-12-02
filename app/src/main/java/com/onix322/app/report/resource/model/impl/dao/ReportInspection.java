package com.onix322.app.report.resource.model.impl.dao;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.onix322.app.report.resource.model.ReportAbstract;
import com.onix322.app.vehicle.resource.model.impl.VehicleAbstract;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity
public class ReportInspection extends ReportAbstract {

    @ManyToOne
    @JoinColumn(name = "vehicle_id", referencedColumnName = "id")
    @JsonIgnoreProperties("inspectionReports")
    private VehicleAbstract vehicle;

}
