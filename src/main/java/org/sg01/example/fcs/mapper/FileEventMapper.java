package org.sg01.example.fcs.mapper;

import org.mapstruct.Mapper;
import org.sg01.example.fcs.dto.ConversionEventDTO;
import org.sg01.example.fcs.model.FileEventModel;

@Mapper(componentModel = "spring")
public interface FileEventMapper {

    ConversionEventDTO toDTO(FileEventModel model);

    FileEventModel toModel(ConversionEventDTO dto);

}
