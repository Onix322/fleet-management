package com.onix322.server.guice;

import com.google.inject.AbstractModule;
import com.google.inject.multibindings.Multibinder;
import com.onix322.server.Server;
import com.onix322.server.config.Hk2IntoGuiceBridge;
import com.onix322.server.impl.TomcatServer;
import jakarta.inject.Singleton;
import jakarta.servlet.Filter;
import jakarta.ws.rs.core.Feature;
import org.glassfish.jersey.media.multipart.MultiPartFeature;

@Singleton
public class ServerModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(Server.class).to(TomcatServer.class);
        install(new Hk2IntoGuiceBridge());

        Multibinder.newSetBinder(binder(), Filter.class);
        Multibinder.newSetBinder(binder(), Feature.class)
                .addBinding()
                .toInstance(new MultiPartFeature());
    }
}
