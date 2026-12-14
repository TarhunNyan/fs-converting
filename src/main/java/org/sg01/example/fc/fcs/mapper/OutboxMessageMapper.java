package org.sg01.example.fc.fcs.mapper;

import org.mapstruct.Mapper;
import org.sg01.example.fc.fcs.entity.OutboxMessage;
import org.sg01.example.fc.fcs.model.OutboxMessageModel;

@Mapper(componentModel = "spring")
public interface OutboxMessageMapper {

    OutboxMessageModel toModel(OutboxMessage entity);

}
