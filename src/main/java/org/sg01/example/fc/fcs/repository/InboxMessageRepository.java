package org.sg01.example.fc.fcs.repository;

import org.sg01.example.fc.fcs.entity.InboxMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InboxMessageRepository extends JpaRepository<InboxMessage, Long> {

}
