package com.flexisaf.secure_school_chat.repository;

import com.flexisaf.secure_school_chat.model.ConversationParticipant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConversationParticipantRepository
        extends JpaRepository<ConversationParticipant, UUID> {
    List<ConversationParticipant> findAllByUser_Id(UUID accountId);

    Page<ConversationParticipant> findAllByConversation_Id(
            UUID conversationId, Pageable pageable);

    List<ConversationParticipant> findAllByConversation_IdOrderByCreatedAtAsc(UUID conversationId);

    List<ConversationParticipant> findAllByConversation_IdAndUser_Id(
            UUID conversationId, UUID accountId);

    boolean existsByConversation_IdAndUser_Id(UUID conversationId, UUID accountId);

    void deleteByConversation_IdAndUser_Id(UUID conversationId, UUID accountId);
}
