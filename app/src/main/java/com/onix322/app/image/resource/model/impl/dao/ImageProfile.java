package com.onix322.app.image.resource.model.impl.dao;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.onix322.app.image.resource.model.ImageAbstract;
import com.onix322.app.image.util.InspectionPerimeter;
import com.onix322.app.vehicle.resource.model.impl.VehicleAbstract;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@Entity
@Table(
        name = "ImageProfile",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_image_profile_vehicle_perimeter",
                columnNames = {"vehicle_id", "inspection_perimeter"})
)
public class ImageProfile extends ImageAbstract {

    @Column(name = "inspection_perimeter", nullable = false)
    @Enumerated(EnumType.STRING)
    private InspectionPerimeter inspectionPerimeter;

    @ManyToOne
    @JoinColumn(name = "vehicle_id", referencedColumnName = "id", nullable = false)
    @JsonIgnoreProperties("images")
    private VehicleAbstract vehicle;
}
