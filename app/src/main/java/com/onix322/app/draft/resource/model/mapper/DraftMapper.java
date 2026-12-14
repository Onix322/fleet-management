package com.onix322.app.draft.resource.model.mapper;

import com.onix322.app.draft.resource.model.dao.DraftVan;
import com.onix322.app.draft.resource.model.dto.DraftVanDto;
import com.onix322.app.draft.resource.model.dto.DraftVanGetDto;
import com.onix322.mapping.MapperConfig;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = MapperConfig.class)
public interface DraftMapper {

    DraftVanDto toDraftVanDto(DraftVan draftVan);

    DraftVan toDraftVan(DraftVanDto draftVanDto);

    DraftVanGetDto toDraftVanGetDto(DraftVan draftVan);

    List<DraftVanGetDto> toDraftVanGetDtos(List<DraftVan> draftVans);
}
