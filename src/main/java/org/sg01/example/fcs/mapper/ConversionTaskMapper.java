package org.sg01.example.fcs.mapper;

import org.mapstruct.Mapper;
import org.sg01.example.fcs.entity.ConversionTask;
import org.sg01.example.fcs.model.ConversionTaskModel;

@Mapper(componentModel = "spring")
public interface ConversionTaskMapper {

    ConversionTaskModel toModel(ConversionTask entity);

}
