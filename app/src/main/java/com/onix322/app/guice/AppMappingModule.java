package com.onix322.app.guice;

import com.onix322.app.image.resource.model.impl.mapper.ImageProfileMapper;
import com.onix322.app.report.resource.model.impl.mapper.ReportMapper;
import com.onix322.app.vehicle.resource.model.impl.mapper.VehicleMapper;
import com.onix322.mapping.guice.MappingModule;

public class AppMappingModule extends MappingModule {

    @Override
    protected void configure() {
        bindMapper(VehicleMapper.class);
        bindMapper(ReportMapper.class);
        bindMapper(ImageProfileMapper.class);
    }
}
