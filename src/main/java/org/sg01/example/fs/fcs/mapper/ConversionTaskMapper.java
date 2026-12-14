package org.sg01.example.fs.fcs.mapper;

import org.mapstruct.Mapper;
import org.sg01.example.fs.fcs.entity.ConversionTask;
import org.sg01.example.fs.fcs.model.ConversionTaskModel;

@Mapper(componentModel = "spring")
public interface ConversionTaskMapper {

    ConversionTaskModel toModel(ConversionTask entity);

}
