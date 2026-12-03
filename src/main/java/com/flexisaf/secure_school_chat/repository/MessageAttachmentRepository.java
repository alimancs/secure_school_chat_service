package com.flexisaf.secure_school_chat.repository;

import com.flexisaf.secure_school_chat.model.MessageAttachment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MessageAttachmentRepository extends JpaRepository<MessageAttachment, UUID> {
    List<MessageAttachment> findAllByMessage_Id(UUID messageId);

    Optional<MessageAttachment> findByIdAndMessage_Id(UUID attachmentId, UUID messageId);

    Optional<MessageAttachment> findByIdAndUploader_Id(UUID attachmentId, UUID uploaderId);

    boolean existsByMessage_Id(UUID messageId);
}
