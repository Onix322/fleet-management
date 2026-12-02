package com.onix322.app.image.resource.model.impl.dao;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.onix322.app.image.resource.model.ImageAbstract;
import com.onix322.app.report.resource.model.impl.dao.ReportDamage;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@Entity
public class ImageDamage extends ImageAbstract {

    @OneToOne
    @JoinColumn(name = "damage_id", referencedColumnName = "id")
    @JsonIgnoreProperties("imageDamage")
    private ReportDamage damage;
}
