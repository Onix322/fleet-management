package com.onix322.app.guice;

import com.google.inject.AbstractModule;
import com.onix322.app.config.WebConfigModule;
import com.onix322.app.draft.guice.DraftModule;
import com.onix322.app.image.guice.ImageModule;
import com.onix322.app.report.guice.ReportModule;
import com.onix322.app.vehicle.guice.VehicleModule;

public class AppModule extends AbstractModule {
    @Override
    protected void configure() {
        // Add modules (plugins)
        install(new WebConfigModule());
        install(new DraftModule());
        install(new VehicleModule());
        install(new ImageModule());
        install(new ReportModule());
    }
}
