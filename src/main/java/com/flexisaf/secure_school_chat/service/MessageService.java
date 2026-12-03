package com.flexisaf.secure_school_chat.service;

import com.flexisaf.secure_school_chat.dto.ApiDtos;
import com.flexisaf.secure_school_chat.model.Account;
import com.flexisaf.secure_school_chat.model.Conversation;
import com.flexisaf.secure_school_chat.model.ConversationParticipant;
import com.flexisaf.secure_school_chat.model.Message;
import com.flexisaf.secure_school_chat.model.MessageAttachment;
import com.flexisaf.secure_school_chat.model.MessageReceipt;
import com.flexisaf.secure_school_chat.repository.ConversationParticipantRepository;
import com.flexisaf.secure_school_chat.repository.MessageReceiptRepository;
import com.flexisaf.secure_school_chat.repository.MessageAttachmentRepository;
import com.flexisaf.secure_school_chat.repository.MessageRepository;
import com.flexisaf.secure_school_chat.type.ReceiptStatus;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MessageService {
    private final MessageRepository messageRepository;
    private final MessageReceiptRepository receiptRepository;
    private final MessageAttachmentRepository attachmentRepository;
    private final ConversationParticipantRepository participantRepository;
    private final ConversationService conversationService;
    private final CurrentAccountService currentAccountService;
    private final StreamEventService streamEventService;
    private final AttachmentService attachmentService;
    private final long deleteWindowSeconds;

    public MessageService(
            MessageRepository messageRepository,
            MessageReceiptRepository receiptRepository,
            MessageAttachmentRepository attachmentRepository,
            ConversationParticipantRepository participantRepository,
            ConversationService conversationService,
            CurrentAccountService currentAccountService,
            StreamEventService streamEventService,
            AttachmentService attachmentService,
            @Value("${chat.message-delete-window-seconds:900}") long deleteWindowSeconds) {
        this.messageRepository = messageRepository;
        this.receiptRepository = receiptRepository;
        this.attachmentRepository = attachmentRepository;
        this.participantRepository = participantRepository;
        this.conversationService = conversationService;
        this.currentAccountService = currentAccountService;
        this.streamEventService = streamEventService;
        this.attachmentService = attachmentService;
        this.deleteWindowSeconds = deleteWindowSeconds;
    }

    @Transactional
    public Map<String, Object> send(UUID conversationId, String idempotencyKey, ApiDtos.SendMessageRequest request) {
        if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.length() > 128) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid Idempotency-Key is required");
        }
        Conversation conversation = conversationService.requireParticipant(conversationId);
        Account sender = currentAccountService.get();
        conversationService.validateDirectMessage(conversation, sender);
        return messageRepository.findByConversation_IdAndSender_IdAndIdempotencyKey(
                        conversationId, sender.getId(), idempotencyKey)
                .map(existing -> {
                    if (!existing.getBody().equals(request.body())) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT, "Idempotency-Key was already used with a different message");
                    }
                    return details(existing);
                })
                .orElseGet(() -> {
                    Message message = new Message(sender, conversation, request.body(), idempotencyKey);
                    if (request.replyToId() != null) {
                        Message parent = messageRepository.findById(request.replyToId())
                                .filter(candidate -> candidate.getConversation().getId().equals(conversationId))
                                .orElseThrow(() -> new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST, "Reply target is not in this conversation"));
                        message.setReplyTo(parent);
                    }
                    messageRepository.save(message);
                    attachmentService.attachToMessage(request.attachmentIds(), message);
                    participantRepository.findAllByConversation_Id(conversationId, PageRequest.of(0, 1000))
                            .getContent().stream()
                            .map(ConversationParticipant::getUser)
                            .filter(recipient -> !recipient.getId().equals(sender.getId()))
                            .forEach(recipient -> receiptRepository.save(new MessageReceipt(recipient, message)));
                    Map<String, Object> response = details(message);
                    streamEventService.publish(conversationId, "message.created", response);
                    return response;
                });
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> list(UUID conversationId, String before, int limit) {
        conversationService.requireParticipant(conversationId);
        int safeLimit = Math.min(Math.max(limit, 1), 100);
        var pageRequest = PageRequest.of(0, safeLimit);
        if (before == null || before.isBlank()) {
            return messageRepository.findAllByConversation_IdOrderByCreatedAtDesc(
                            conversationId, pageRequest)
                    .getContent().stream().map(this::details).toList();
        }
        UUID cursor;
        try {
            cursor = UUID.fromString(before);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "before must be a message UUID");
        }
        Message cursorMessage = messageRepository.findByIdAndConversation_Id(cursor, conversationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid message cursor"));
        return messageRepository.findAllByConversation_IdAndCreatedAtBeforeOrderByCreatedAtDesc(
                        conversationId, cursorMessage.getCreatedAt(), pageRequest)
                .getContent().stream().map(this::details).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> get(UUID messageId) {
        Message message = getMessage(messageId);
        conversationService.requireParticipant(message.getConversation().getId());
        return details(message);
    }

    @Transactional
    public void delete(UUID messageId) {
        Message message = getMessage(messageId);
        conversationService.requireParticipant(message.getConversation().getId());
        Account caller = currentAccountService.get();
        if (!message.getSender().getId().equals(caller.getId())) {
            throw new AccessDeniedException("Only the sender can delete this message");
        }
        if (message.getDeletedAt() != null) {
            return;
        }
        if (message.getCreatedAt().plusSeconds(deleteWindowSeconds).isBefore(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.GONE, "Message delete window has expired");
        }
        message.setDeletedAt(Instant.now());
    }

    @Transactional
    public int markDelivered(List<UUID> messageIds) {
        return updateReceipts(messageIds, false);
    }

    @Transactional
    public int markRead(List<UUID> messageIds) {
        return updateReceipts(messageIds, true);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> receipts(UUID messageId) {
        Message message = getMessage(messageId);
        if (!message.getSender().getId().equals(currentAccountService.get().getId())) {
            throw new AccessDeniedException("Only the message sender can view receipts");
        }
        return receiptRepository.findAllByMessage_Id(messageId).stream()
                .map(this::receiptDetails).toList();
    }

    @Transactional(readOnly = true)
    public long unreadCount(UUID conversationId) {
        conversationService.requireParticipant(conversationId);
        return receiptRepository.countByRecipient_IdAndMessage_Conversation_IdAndStatusNot(
                currentAccountService.get().getId(), conversationId, ReceiptStatus.READ);
    }

    private int updateReceipts(List<UUID> messageIds, boolean read) {
        Account recipient = currentAccountService.get();
        int updated = 0;
        Instant now = Instant.now();
        for (UUID messageId : messageIds.stream().distinct().toList()) {
            Message message = getMessage(messageId);
            conversationService.requireParticipant(message.getConversation().getId());
            MessageReceipt receipt = receiptRepository.findAllByMessage_IdAndRecipient_Id(
                            messageId, recipient.getId()).stream().findFirst()
                    .orElseThrow(() -> new AccessDeniedException("Message is not addressed to this account"));
            if (read) {
                if (receipt.getDeliveredAt() == null) {
                    receipt.setDeliveredAt(now);
                }
                if (receipt.getReadAt() == null) {
                    receipt.setReadAt(now);
                    receipt.setStatus(ReceiptStatus.READ);
                    updated++;
                    streamEventService.publish(message.getConversation().getId(), "receipt.read",
                            receiptDetails(receipt));
                }
            } else if (receipt.getDeliveredAt() == null) {
                receipt.setDeliveredAt(now);
                receipt.setStatus(ReceiptStatus.DELIVERED);
                updated++;
                streamEventService.publish(message.getConversation().getId(), "receipt.delivered",
                        receiptDetails(receipt));
            }
        }
        return updated;
    }

    private Message getMessage(UUID id) {
        return messageRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Message not found"));
    }

    private Map<String, Object> details(Message message) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", message.getId());
        result.put("conversationId", message.getConversation().getId());
        result.put("sender", com.flexisaf.secure_school_chat.dto.AccountSummary.from(message.getSender()));
        result.put("body", message.getDeletedAt() == null ? message.getBody() : null);
        result.put("deleted", message.getDeletedAt() != null);
        result.put("createdAt", message.getCreatedAt());
        result.put("replyToId", message.getReplyTo() == null ? null : message.getReplyTo().getId());
        result.put("attachments", attachmentRepository.findAllByMessage_Id(message.getId()).stream()
                .map(this::attachmentDetails).toList());
        result.put("receipts", receiptRepository.findAllByMessage_Id(message.getId())
                .stream().map(this::receiptDetails).toList());
        return result;
    }

    private Map<String, Object> attachmentDetails(MessageAttachment attachment) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", attachment.getId());
        result.put("fileName", attachment.getName());
        result.put("mediaType", attachment.getMediaType());
        result.put("byteLen", attachment.getSize());
        result.put("sha256", attachment.getSha256());
        return result;
    }

    private Map<String, Object> receiptDetails(MessageReceipt receipt) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("recipient", com.flexisaf.secure_school_chat.dto.AccountSummary.from(receipt.getRecipient()));
        result.put("status", receipt.getStatus());
        result.put("deliveredAt", receipt.getDeliveredAt());
        result.put("readAt", receipt.getReadAt());
        return result;
    }
}
