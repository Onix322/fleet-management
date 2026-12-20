package com.onix322.app.vehicle.resource.model.impl;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode(callSuper = true)
@Data
@Entity
@ToString(callSuper = true)
@Table(name = "vehicle_non_motorized")
public class VehicleNonMotorized extends VehicleAbstract {
}
