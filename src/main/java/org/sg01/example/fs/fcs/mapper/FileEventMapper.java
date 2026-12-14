package org.sg01.example.fs.fcs.mapper;

import org.mapstruct.Mapper;
import org.sg01.example.fs.fcs.dto.ConversionEventDTO;
import org.sg01.example.fs.fcs.model.FileEventModel;

@Mapper(componentModel = "spring")
public interface FileEventMapper {

    ConversionEventDTO toDTO(FileEventModel model);

    FileEventModel toModel(ConversionEventDTO dto);

}
