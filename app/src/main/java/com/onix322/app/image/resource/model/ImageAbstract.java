package com.onix322.app.image.resource.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.net.URI;
import java.util.UUID;

@Data
@Entity
@Table(name = "image")
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public class ImageAbstract implements Image {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "image_path", nullable = false)
    private URI path;

    // the file actual human-readable name witch will be stored in the database
    // NOT ON THE DISK | THAT IS THE UUID
    @Column(name = "name")
    private String name;

    @Column(name = "width", nullable = false)
    private Double width;

    @Column(name = "height", nullable = false)
    private Double height;

    @Column(name = "aspect_ratio_height", nullable = false)
    private Integer aspectRatioHeight;

    @Column(name = "aspect_ratio_width", nullable = false)
    private Integer aspectRatioWidth;

}
