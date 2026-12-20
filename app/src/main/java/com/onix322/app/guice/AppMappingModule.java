package com.onix322.app.guice;

import com.onix322.app.draft.resource.model.dao.DraftVan;
import com.onix322.app.draft.resource.model.mapper.DraftMapper;
import com.onix322.app.draft.resource.model.mapper.DraftReportMapper;
import com.onix322.app.image.resource.model.impl.mapper.ImageMapper;
import com.onix322.app.report.resource.model.impl.mapper.ReportMapper;
import com.onix322.app.vehicle.resource.model.impl.mapper.VehicleMapper;
import com.onix322.mapping.guice.MappingModule;

public class AppMappingModule extends MappingModule {

    @Override
    protected void configure() {
        bindMapper(VehicleMapper.class);
        bindMapper(ReportMapper.class);
        bindMapper(ImageMapper.class);
        bindMapper(DraftMapper.class);
        bindMapper(DraftReportMapper.class);
    }
}
