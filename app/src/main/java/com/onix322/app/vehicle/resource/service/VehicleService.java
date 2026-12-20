package com.onix322.app.vehicle.resource.service;

import com.onix322.app.draft.resource.model.Draft;
import com.onix322.app.draft.resource.model.DraftAbstract;
import com.onix322.app.vehicle.resource.model.impl.VehicleAbstract;
import com.onix322.app.vehicle.resource.repository.VehicleRepository;
import com.onix322.http.exception.client.BadRequestException;
import com.onix322.http.exception.client.NotFoundException;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

@Singleton
public class VehicleService<T extends VehicleAbstract> {

    protected final VehicleRepository<T> repository;

    @Inject
    public VehicleService(VehicleRepository<T> repository) {
        this.repository = repository;
    }

    public T create(T van) {
        if (van.getBrand() == null || van.getOwnType() == null || van.getImages().isEmpty()) {
            throw new BadRequestException("Vehicle details or profile images cannot be null / empty");
        }
        return repository.save(van);
    }

    public List<T> getAll() {
        return repository.findAll();
    }

    public Boolean delete(UUID id) {
        if (id == null) {
            throw new BadRequestException("id cannot be null");
        }
        return this.repository.delete(id);
    }

    public T getById(UUID id) {
        if (id == null) {
            throw new BadRequestException("Vehicle id is required");
        }
        Optional<T> optional = repository.find(id);
        return optional.orElseThrow(() -> new NotFoundException("Vehicle not found"));
    }

    public T update(UUID id, T van) {
        if(van == null || id == null) {
            throw new BadRequestException("Vehicle or id cannot be null");
        }
        van.setId(id);
        return repository.save(van);
    }

    public Boolean exists(UUID id) {
        if (id == null) {
            throw new BadRequestException("id cannot be null");
        }
        return repository.exists(id);
    }

    public <D extends DraftAbstract> T createFromDraft(Class<D> draftClass, UUID id, Function<D, T> mapper) {
        if (id == null) {
            throw new BadRequestException("Id cannot be null");
        }
        return repository.createFromDraft(draftClass, id, mapper);
    }
}
