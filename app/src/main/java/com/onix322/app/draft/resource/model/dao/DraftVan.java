package com.onix322.app.draft.resource.model.dao;

import com.onix322.app.draft.resource.model.DraftAbstract;
import com.onix322.app.vehicle.resource.model.impl.dao.Van;
import com.onix322.app.vehicle.util.OperationalStatus;
import com.onix322.app.vehicle.util.OwnershipType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.sql.Date;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Entity
@Data
@Table(name = "draft_van")
public class DraftVan extends DraftAbstract {
    @Column(name = "vin")
    private String vin;

    @Column(name = "last_pti")
    private Date lastPTI;

    @Column(name = "license_plate")
    private String licensePlate;

    @Column(name = "brand")
    private String brand;

    @Column(name = "model")
    private String model;

    @Column(name = "construction_year")
    private Date constructionYear;

    @Column(name = "ownership_type")
    @Enumerated(EnumType.STRING)
    private OwnershipType ownType;

    @Column(name = "registration_date")
    private Date registrationDate;

    @Column(name = "total_mileage")
    private Long totalMileage;

    @Column(name = "operational_status")
    @Enumerated(EnumType.STRING)
    private OperationalStatus operationalStatus;

    @ElementCollection
    @CollectionTable(name = "draft_van_images", joinColumns = @JoinColumn(name = "draft_id"))
    @Column(name = "image")
    private List<String> images;

    @OneToOne(mappedBy = "draft", fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonIgnore
    private Van van;
}
