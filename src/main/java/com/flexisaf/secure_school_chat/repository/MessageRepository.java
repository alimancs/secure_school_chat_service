package com.flexisaf.secure_school_chat.repository;

import com.flexisaf.secure_school_chat.model.Message;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MessageRepository extends JpaRepository<Message, UUID> {
    Page<Message> findAllByConversation_IdOrderByCreatedAtDesc(
            UUID conversationId, Pageable pageable);

    Page<Message> findAllBySender_IdOrderByCreatedAtDesc(UUID accountId, Pageable pageable);

    Optional<Message> findByIdAndConversation_Id(UUID messageId, UUID conversationId);
}
