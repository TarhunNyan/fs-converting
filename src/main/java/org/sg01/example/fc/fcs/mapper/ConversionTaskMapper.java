package org.sg01.example.fc.fcs.mapper;

import org.mapstruct.Mapper;
import org.sg01.example.fc.fcs.entity.ConversionTask;
import org.sg01.example.fc.fcs.model.ConversionTaskModel;

@Mapper(componentModel = "spring")
public interface ConversionTaskMapper {

    ConversionTaskModel toModel(ConversionTask entity);

}
