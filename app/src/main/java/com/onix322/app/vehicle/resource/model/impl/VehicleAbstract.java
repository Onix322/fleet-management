package com.onix322.app.vehicle.resource.model.impl;

import com.fasterxml.jackson.annotation.*;
import com.onix322.app.draft.resource.model.DraftAbstract;
import com.onix322.app.draft.resource.model.dao.DraftVan;
import com.onix322.app.image.resource.model.impl.dao.ImageProfile;
import com.onix322.app.report.resource.model.impl.dao.ReportDamage;
import com.onix322.app.report.resource.model.impl.dao.ReportInspection;
import com.onix322.app.vehicle.resource.model.Vehicle;
import com.onix322.app.vehicle.util.OperationalStatus;
import com.onix322.app.vehicle.util.OwnershipType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;

import java.sql.Date;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@Table(name = "vehicle")
@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public abstract class VehicleAbstract implements Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "operational_status", nullable = false)
    private OperationalStatus operationalStatus;

    @Column(name = "brand", nullable = false)
    private String brand;

    @Column(name = "model")
    private String model;

    @Column(name = "construction_year")
    private Date constructionYear;

    @Column(name = "ownership_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private OwnershipType ownType;

    @Column(name = "registration_date")
    private Date registrationDate;

    @Column(name = "total_mileage")
    private Long totalMileage;

    @OneToMany(
            mappedBy = "vehicle",
            orphanRemoval = true,
            cascade = CascadeType.ALL
    )
    @JsonIgnoreProperties("vehicle")
    @BatchSize(size = 10)
    private List<ImageProfile> images;

    @OneToMany(
            mappedBy = "vehicle",
            orphanRemoval = true,
            cascade = CascadeType.ALL
    )
    @JsonIgnoreProperties("vehicle")
    @BatchSize(size = 10)
    private List<ReportInspection> reportInspections;

    @OneToMany(
            mappedBy = "vehicle",
            orphanRemoval = true,
            cascade = CascadeType.ALL
    )
    @JsonIgnoreProperties("vehicle")
    @BatchSize(size = 10)
    private List<ReportDamage> reportDamages;
}
