package org.sg01.example.fc.fcs.mapper;

import org.mapstruct.Mapper;
import org.sg01.example.fc.fcs.dto.ConversionEventDTO;
import org.sg01.example.fc.fcs.model.FileEventModel;

@Mapper(componentModel = "spring")
public interface FileEventMapper {

    ConversionEventDTO toDTO(FileEventModel model);

    FileEventModel toModel(ConversionEventDTO dto);

}
