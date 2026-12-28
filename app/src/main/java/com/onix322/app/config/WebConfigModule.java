package com.onix322.app.config;

import com.google.inject.AbstractModule;
import com.onix322.web.cors.CorsRegistry;
import jakarta.inject.Inject;

public class WebConfigModule extends AbstractModule {
    @Override
    protected void configure() {
        requestInjection(this);
    }

    @Inject
    public void corsConfig(CorsRegistry registry) {
        registry.allowMapping("https://localhost:4200")
                .allowAllMethods()
                .allowHeader("Content-type");
    }
}
