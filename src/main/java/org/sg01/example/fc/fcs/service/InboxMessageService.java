package org.sg01.example.fc.fcs.service;

import lombok.RequiredArgsConstructor;
import org.sg01.example.fc.fcs.dto.ConversionEventDTO;
import org.sg01.example.fc.fcs.entity.InboxMessage;
import org.sg01.example.fc.fcs.enums.InboxMessageStatus;
import org.sg01.example.fc.fcs.model.InboxEnvelope;
import org.sg01.example.fc.fcs.repository.InboxMessageRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InboxMessageService {

    private final InboxMessageRepository inboxMessageRepository;
    private final JsonMapper jsonMapper;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Optional<InboxMessage> tryCreate(InboxEnvelope<ConversionEventDTO> envelope) {
        InboxMessage entity = new InboxMessage();
        ConversionEventDTO value = envelope.value();
        entity.setMessageId(value.getMessageId());
        entity.setPartition(envelope.partition());
        entity.setOffset(envelope.offset());
        entity.setStatus(InboxMessageStatus.RECEIVED);
        entity.setPayload(jsonMapper.valueToTree(value));
        try {
            inboxMessageRepository.saveAndFlush(entity);
            return Optional.of(entity);
        } catch (DataIntegrityViolationException e) {
            return Optional.empty();
        }
    }

}