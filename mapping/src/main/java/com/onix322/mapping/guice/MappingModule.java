package com.onix322.mapping.guice;

import com.google.inject.AbstractModule;
import com.google.inject.Singleton;
import org.mapstruct.factory.Mappers;

/**
 * Base module for MapStruct mappers. Subclasses declare the mapper interfaces they
 * expose; the generated {@code *Impl} class is resolved by MapStruct itself so no
 * generated class is referenced at compile time.
 */
public class MappingModule extends AbstractModule {

    protected final <T> void bindMapper(Class<T> mapperType) {
        bind(mapperType)
                .toProvider(() -> Mappers.getMapper(mapperType))
                .in(Singleton.class);
    }
}
