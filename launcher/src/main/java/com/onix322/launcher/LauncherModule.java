package com.onix322.launcher;

import com.google.inject.AbstractModule;
import com.onix322.app.guice.AppMappingModule;
import com.onix322.app.guice.AppModule;
import com.onix322.config.guice.ConfigModule;
import com.onix322.guice.ExifExtractorModule;
import com.onix322.guice.SecurityModule;
import com.onix322.http.exception.guice.HttpExceptionModule;
import com.onix322.persistence.guice.PersistenceModule;
import com.onix322.server.Server;
import com.onix322.server.guice.ServerModule;

public class LauncherModule extends AbstractModule {

    @Override
    protected void configure() {
        install(new ServerModule());
        install(new ConfigModule());
        install(new PersistenceModule());
        install(new SecurityModule());
        install(new ExifExtractorModule());
        install(new HttpExceptionModule());
        install(new AppModule());
        install(new AppMappingModule());
    }

    public static void main(String[] args) {
        Server.launch(new LauncherModule());
    }
}
