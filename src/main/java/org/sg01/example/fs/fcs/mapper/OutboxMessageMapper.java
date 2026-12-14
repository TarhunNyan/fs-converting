package org.sg01.example.fs.fcs.mapper;

import org.mapstruct.Mapper;
import org.sg01.example.fs.fcs.entity.OutboxMessage;
import org.sg01.example.fs.fcs.model.OutboxMessageModel;

@Mapper(componentModel = "spring")
public interface OutboxMessageMapper {

    OutboxMessageModel toModel(OutboxMessage entity);

}
