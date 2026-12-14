package org.sg01.example.fs.fcs.repository;

import org.sg01.example.fs.fcs.entity.InboxMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InboxMessageRepository extends JpaRepository<InboxMessage, Long> {

}
