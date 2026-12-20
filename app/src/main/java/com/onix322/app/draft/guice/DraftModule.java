package com.onix322.app.draft.guice;

import com.google.inject.AbstractModule;
import com.onix322.app.draft.resource.model.DraftAbstract;
import com.onix322.app.draft.resource.model.DraftReportAbstract;
import com.onix322.app.draft.resource.model.dao.DraftDamageImage;
import com.onix322.app.draft.resource.model.dao.DraftImage;
import com.onix322.app.draft.resource.model.dao.DraftInspectionImage;
import com.onix322.app.draft.resource.model.dao.DraftReportDamage;
import com.onix322.app.draft.resource.model.dao.DraftReportInspection;
import com.onix322.app.draft.resource.model.dao.DraftVan;
import com.onix322.app.draft.resource.reposiotry.DraftRepository;
import onix322.initializer.guice.InitializerModule;

import java.util.Set;

public class DraftModule extends AbstractModule {

    private static final Set<Class<?>> IMAGE_ENTITIES = Set.of(
            DraftAbstract.class,
            DraftImage.class,
            DraftVan.class,
            DraftReportAbstract.class,
            DraftReportInspection.class,
            DraftReportDamage.class,
            DraftInspectionImage.class,
            DraftDamageImage.class
    );

    @Override
    protected void configure() {
        install(new InitializerModule(IMAGE_ENTITIES, DraftRepository.class));
    }

}
