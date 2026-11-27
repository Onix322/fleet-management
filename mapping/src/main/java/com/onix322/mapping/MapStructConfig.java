package com.onix322.mapping;

import org.mapstruct.MapperConfig;

/**
 * Shared MapStruct configuration. Every application mapper references it through
 * {@code @Mapper(config = MapStructConfig.class)} so behaviour stays consistent.
 */
@MapperConfig
public interface MapStructConfig {
}
