package com.onix322.app.vehicle.resource.service;

import com.onix322.app.draft.resource.model.dao.DraftVan;
import com.onix322.app.vehicle.resource.model.impl.dao.Van;
import com.onix322.app.vehicle.resource.model.impl.dto.*;
import com.onix322.app.vehicle.resource.model.impl.mapper.VehicleMapper;
import com.onix322.app.vehicle.resource.repository.VehicleRepository;
import com.onix322.http.exception.client.BadRequestException;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

@Singleton
public class VanService extends VehicleService<Van> {

    private final VehicleMapper vanMapper;

    @Inject
    public VanService(VehicleRepository<Van> vanRepository, VehicleMapper vanMapper) {
        super(vanRepository);
        this.vanMapper = vanMapper;
    }

    public VanPageDto createFromDraft(@NotNull UUID id) {
        if (id == null) {
            throw new BadRequestException("Id cannot be null");
        }
        Van van = super.createFromDraft(DraftVan.class, id, vanMapper::toVanFromDraft);
        return vanMapper.toVanPageDto(van);
    }

    public VehicleMotorizedDto update(UUID id, VanUpdateDto vanDto) {
        if (vanDto == null || id == null) {
            throw new BadRequestException("VanDto must not be null and must have an id");
        }
        Van van = super.getById(id);
        vanMapper.updateVan(vanDto, van);
        Van updatedVan = super.update(id, van);
        return vanMapper.toVehicleMotorizedDto(updatedVan);
    }

    public List<VanGetAllDto> getAllVans() {
        return super.getAll()
                .stream()
                .map(vanMapper::toVanSummaryDto)
                .toList();
    }

    public VanPageDto getVanPage(UUID id) {
        if (id == null) {
            throw new BadRequestException("Id cannot be null");
        }
        Van van = super.getById(id);
        return vanMapper.toVanPageDto(van);
    }
}
