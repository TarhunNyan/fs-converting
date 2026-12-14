package org.sg01.example.fcs.repository;

import org.sg01.example.fcs.entity.InboxMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InboxMessageRepository extends JpaRepository<InboxMessage, Long> {

}
