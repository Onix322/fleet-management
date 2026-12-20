package com.onix322.app.draft.resource.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.onix322.app.vehicle.resource.model.impl.VehicleAbstract;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Data
@Entity
@Table(name = "draft_report")
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public abstract class DraftReportAbstract extends DraftAbstract {
    @Column(name = "title")
    private String title;

    @Column(name = "description")
    private String description;

    @Column(name = "status")
    private String status;

    @ManyToOne
    @JoinColumn(name = "vehicle_id", referencedColumnName = "id", nullable = false)
    @JsonIgnoreProperties({"images", "reportInspections", "reportDamages"})
    private VehicleAbstract vehicle;
}
