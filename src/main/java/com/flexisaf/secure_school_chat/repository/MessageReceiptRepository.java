package com.flexisaf.secure_school_chat.repository;

import com.flexisaf.secure_school_chat.model.MessageReceipt;
import com.flexisaf.secure_school_chat.type.ReceiptStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MessageReceiptRepository extends JpaRepository<MessageReceipt, UUID> {
    List<MessageReceipt> findAllByMessage_Id(UUID messageId);

    List<MessageReceipt> findAllByRecipient_Id(UUID accountId);

    List<MessageReceipt> findAllByRecipient_IdAndStatus(
            UUID accountId, ReceiptStatus status);

    List<MessageReceipt> findAllByMessage_IdAndRecipient_Id(
            UUID messageId, UUID accountId);

    boolean existsByMessage_IdAndRecipient_Id(UUID messageId, UUID accountId);

    long countByRecipient_IdAndMessage_Conversation_IdAndStatusNot(
            UUID accountId, UUID conversationId, ReceiptStatus status);
}
