package com.onix322.app.draft.resource.model.mapper;

import com.onix322.app.draft.resource.model.dao.DraftImage;
import com.onix322.app.draft.resource.model.dao.DraftVan;
import com.onix322.app.draft.resource.model.dto.DraftImageDto;
import com.onix322.app.draft.resource.model.dto.DraftVanDto;
import com.onix322.app.draft.resource.model.dto.DraftVanGetDto;
import com.onix322.mapping.MapperConfig;
import org.mapstruct.*;

import java.util.List;

@Mapper(config = MapperConfig.class)
public interface DraftMapper {

    DraftVanDto toDraftVanDto(DraftVan draftVan);

    DraftVan toDraftVan(DraftVanDto draftVanDto);

    DraftVanGetDto toDraftVanGetDto(DraftVan draftVan);

    DraftImageDto toDraftImageDto(DraftImage draftImage);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "draftStatus", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "van", ignore = true)
    void updateDraftVan(DraftVanDto draftVanDto, @MappingTarget DraftVan draftVan);

    List<DraftVanGetDto> toDraftVanGetDtos(List<DraftVan> draftVans);
}
