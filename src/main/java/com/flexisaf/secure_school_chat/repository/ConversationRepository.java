package com.flexisaf.secure_school_chat.repository;

import com.flexisaf.secure_school_chat.model.Conversation;
import com.flexisaf.secure_school_chat.type.ConversationType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, UUID> {
    Optional<Conversation> findByDirectKeyAndType(String directKey, ConversationType type);

    Page<Conversation> findAllByType(ConversationType type, Pageable pageable);

    Page<Conversation> findAllByTitleContainingIgnoreCase(String title, Pageable pageable);
}
