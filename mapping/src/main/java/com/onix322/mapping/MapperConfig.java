package com.onix322.mapping;

/**
 * Shared MapStruct configuration. Every application mapper references it through
 * {@code @Mapper(config = MapStructConfig.class)} so behaviour stays consistent.
 */
@org.mapstruct.MapperConfig
public interface MapperConfig {
}
