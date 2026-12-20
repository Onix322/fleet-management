package com.onix322.app.draft.resource.service;

import com.onix322.app.draft.resource.model.mapper.DraftMapper;
import com.onix322.app.draft.resource.reposiotry.DraftRepository;
import com.onix322.app.draft.util.DraftStatus;
import com.onix322.http.exception.client.BadRequestException;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.inject.Singleton;

import java.util.List;

@Singleton
public class DraftService<T> {

    private String storageLocation;
    private DraftRepository<T> draftRepository;

    @Inject
    public DraftService(@Named("storage.location") String storageLocation, DraftRepository<T> draftRepository) {
        this.storageLocation = storageLocation;
        this.draftRepository = draftRepository;
    }

    public T create(T draft){
        if(draft == null){
            throw new BadRequestException("draft parameter cannot be null");
        }

        return this.draftRepository.save(draft);
    }

    public List<T> getAllDrafts() {
        return this.draftRepository.findAll();
    }
}
