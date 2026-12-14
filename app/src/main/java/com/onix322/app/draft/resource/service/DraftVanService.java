package com.onix322.app.draft.resource.service;

import com.onix322.app.draft.resource.model.dao.DraftVan;
import com.onix322.app.draft.resource.model.dto.DraftVanDto;
import com.onix322.app.draft.resource.model.dto.DraftVanGetDto;
import com.onix322.app.draft.resource.model.mapper.DraftMapper;
import com.onix322.app.draft.resource.reposiotry.DraftRepository;
import com.onix322.app.draft.util.DraftStatus;
import com.onix322.http.exception.client.BadRequestException;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.inject.Singleton;

import java.time.Instant;
import java.util.List;


@Singleton
public class DraftVanService extends DraftService<DraftVan> {

    private final DraftMapper draftMapper;

    @Inject
    public DraftVanService(@Named("storage.location") String storageLocation, DraftRepository<DraftVan> draftRepository, DraftMapper draftMapper) {
        super(storageLocation, draftRepository);
        this.draftMapper = draftMapper;
    }

    public DraftVanGetDto create(DraftVanDto draftVanDto) {
        if(draftVanDto == null){
            throw new BadRequestException("draft parameter cannot be null");
        }

        DraftVan draftVan = draftMapper.toDraftVan(draftVanDto);
        draftVan.setDraftStatus(DraftStatus.IN_PROGRESS);
        draftVan.setCreatedAt(Instant.now());
        return draftMapper.toDraftVanGetDto(super.create(draftVan));
    }

    public List<DraftVanGetDto> getAll() {
        return super.getAllDrafts()
                .stream()
                .map(draftMapper::toDraftVanGetDto)
                .toList();
    }
}
