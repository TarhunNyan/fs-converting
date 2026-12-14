package org.sg01.example.fcs.mapper;

import org.mapstruct.Mapper;
import org.sg01.example.fcs.entity.OutboxMessage;
import org.sg01.example.fcs.model.OutboxMessageModel;

@Mapper(componentModel = "spring")
public interface OutboxMessageMapper {

    OutboxMessageModel toModel(OutboxMessage entity);

}
