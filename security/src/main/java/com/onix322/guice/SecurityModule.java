package com.onix322.guice;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.multibindings.Multibinder;
import com.onix322.web.cors.CorsRegistry;
import com.onix322.web.cors.CorsSecurity;
import jakarta.inject.Singleton;
import jakarta.servlet.Filter;

public class SecurityModule extends AbstractModule {
    @Override
    protected void configure() {
        Multibinder.newSetBinder(binder(), Filter.class)
                .addBinding()
                .to(CorsSecurity.class)
                .asEagerSingleton();
    }

    @Provides
    @Singleton
    public CorsRegistry provideCorsRegistry() {
        return new CorsRegistry();
    }

    @Provides
    @Singleton
    public CorsSecurity provideCorsSecurity(CorsRegistry registry) {
        return new CorsSecurity(registry);
    }
}
