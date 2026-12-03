package com.flexisaf.secure_school_chat.service;

import com.flexisaf.secure_school_chat.dto.ApiDtos;
import com.flexisaf.secure_school_chat.exception.DirectMessageNotAllowedException;
import com.flexisaf.secure_school_chat.model.Account;
import com.flexisaf.secure_school_chat.model.Conversation;
import com.flexisaf.secure_school_chat.model.ConversationParticipant;
import com.flexisaf.secure_school_chat.model.UserRole;
import com.flexisaf.secure_school_chat.repository.AccountRepository;
import com.flexisaf.secure_school_chat.repository.ConversationParticipantRepository;
import com.flexisaf.secure_school_chat.repository.ConversationRepository;
import com.flexisaf.secure_school_chat.repository.MessageReceiptRepository;
import com.flexisaf.secure_school_chat.repository.MessageRepository;
import com.flexisaf.secure_school_chat.repository.UserRoleRepository;
import com.flexisaf.secure_school_chat.service.StreamEventService;
import com.flexisaf.secure_school_chat.type.ConversationRole;
import com.flexisaf.secure_school_chat.type.ConversationType;
import com.flexisaf.secure_school_chat.type.ReceiptStatus;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ConversationService {
    private record ConversationActivity(Conversation conversation, Instant lastActivity) {}

    private final ConversationRepository conversationRepository;
    private final ConversationParticipantRepository participantRepository;
    private final AccountRepository accountRepository;
    private final UserRoleRepository userRoleRepository;
    private final MessageReceiptRepository receiptRepository;
    private final MessageRepository messageRepository;
    private final CurrentAccountService currentAccountService;
    private final DirectConversationPolicy directPolicy;
    private final StreamEventService streamEventService;
    private final TransactionTemplate transactionTemplate;

    public ConversationService(
            ConversationRepository conversationRepository,
            ConversationParticipantRepository participantRepository,
            AccountRepository accountRepository,
            UserRoleRepository userRoleRepository,
            MessageReceiptRepository receiptRepository,
            MessageRepository messageRepository,
            CurrentAccountService currentAccountService,
            DirectConversationPolicy directPolicy,
            StreamEventService streamEventService,
            PlatformTransactionManager transactionManager) {
        this.conversationRepository = conversationRepository;
        this.participantRepository = participantRepository;
        this.accountRepository = accountRepository;
        this.userRoleRepository = userRoleRepository;
        this.receiptRepository = receiptRepository;
        this.messageRepository = messageRepository;
        this.currentAccountService = currentAccountService;
        this.directPolicy = directPolicy;
        this.streamEventService = streamEventService;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    public Map<String, Object> create(ApiDtos.ConversationCreateRequest request) {
        Account caller = currentAccountService.get();
        ConversationType type = request.type() == null ? ConversationType.DIRECT : request.type();
        if (type == ConversationType.DIRECT) {
            if (request.participantIds().size() != 1) {
                denyDirect(DirectConversationPolicy.Reason.NO_ROSTER_RELATIONSHIP);
            }
            Account target = accountRepository.findById(request.participantIds().get(0)).orElse(null);
            evaluateDirect(caller, target);
            String directKey = directKey(caller.getId(), target.getId());
            try {
                return transactionTemplate.execute(status -> createOrReturnDirect(
                        caller, target, request.title(), directKey));
            } catch (DataIntegrityViolationException ex) {
                return transactionTemplate.execute(status -> conversationRepository
                        .findByDirectKeyAndType(directKey, ConversationType.DIRECT)
                        .map(this::details)
                        .orElseThrow(() -> ex));
            }
        }
        requireRole(caller, "ADMIN", "TEACHER", "PARENT");
        if (!hasRole(caller, "ADMIN", "TEACHER")) {
            throw new AccessDeniedException("Only teachers or administrators can create group conversations");
        }
        return transactionTemplate.execute(status -> createGroupConversation(caller, request, type));
    }

    @Transactional(readOnly = true)
    public void validateDirectMessage(Conversation conversation, Account sender) {
        if (conversation.getType() != ConversationType.DIRECT) {
            return;
        }
        List<ConversationParticipant> participants =
                participantRepository.findAllByConversation_IdOrderByCreatedAtAsc(conversation.getId());
        Account target = participants.stream()
                .map(ConversationParticipant::getUser)
                .filter(account -> !account.getId().equals(sender.getId()))
                .findFirst()
                .orElse(null);
        if (participants.size() != 2 || target == null) {
            denyDirect(DirectConversationPolicy.Reason.NO_ROSTER_RELATIONSHIP);
        }
        evaluateDirect(sender, target);
    }

    private Map<String, Object> createOrReturnDirect(
            Account caller, Account target, String title, String key) {
        var existing = conversationRepository.findByDirectKeyAndType(key, ConversationType.DIRECT);
        if (existing.isPresent()) {
            return details(existing.get());
        }
        Conversation conversation = new Conversation(ConversationType.DIRECT, title.trim());
        conversation.setDirectKey(key);
        conversationRepository.saveAndFlush(conversation);
        participantRepository.save(new ConversationParticipant(
                caller, conversation, resolveConversationRole(caller)));
        participantRepository.save(new ConversationParticipant(
                target, conversation, resolveConversationRole(target)));
        return details(conversation);
    }

    private Map<String, Object> createGroupConversation(
            Account caller, ApiDtos.ConversationCreateRequest request, ConversationType type) {
        List<Account> requested = request.participantIds().stream().distinct()
                .map(this::getAccount).toList();
        Conversation conversation = conversationRepository.save(new Conversation(type, request.title().trim()));
        List<Account> participants = new ArrayList<>();
        participants.add(caller);
        participants.addAll(requested);
        participants.stream().collect(java.util.stream.Collectors.toMap(
                Account::getId, account -> account, (first, ignored) -> first))
                .values()
                .forEach(account -> participantRepository.save(new ConversationParticipant(
                        account, conversation, resolveConversationRole(account))));
        return details(conversation);
    }

    private void evaluateDirect(Account initiator, Account target) {
        DirectConversationPolicy.Decision decision = directPolicy.evaluate(initiator, target);
        if (!decision.allowed()) {
            denyDirect(decision.reason());
        }
    }

    private void denyDirect(DirectConversationPolicy.Reason reason) {
        throw new DirectMessageNotAllowedException(reason);
    }

    private String directKey(UUID first, UUID second) {
        String firstId = first.toString();
        String secondId = second.toString();
        return firstId.compareTo(secondId) < 0
                ? firstId + ":" + secondId
                : secondId + ":" + firstId;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> list(int page, int size) {
        Account caller = currentAccountService.get();
        int safeSize = Math.min(Math.max(size, 1), 100);
        return participantRepository.findAllByUser_Id(caller.getId()).stream()
                .map(ConversationParticipant::getConversation)
                .filter(conversation -> conversation.getArchivedAt() == null)
                .map(conversation -> new ConversationActivity(conversation, lastActivity(conversation)))
                .sorted(java.util.Comparator.comparing(ConversationActivity::lastActivity).reversed())
                .skip((long) Math.max(page, 0) * safeSize)
                .limit(safeSize)
                .map(activity -> details(activity.conversation()))
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> get(UUID id) {
        return details(requireParticipant(id));
    }

    @Transactional
    public Map<String, Object> update(UUID id, ApiDtos.ConversationUpdateRequest request) {
        Account caller = currentAccountService.get();
        Conversation conversation = requireOwnerOrAdmin(id, caller);
        if (request.title() != null && conversation.getType() == ConversationType.GROUP) {
            conversation.setTitle(request.title().trim());
        }
        if (request.type() != null && request.type() != conversation.getType()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Conversation type cannot be changed");
        }
        return details(conversation);
    }

    @Transactional
    public void archive(UUID id) {
        Conversation conversation = requireOwnerOrAdmin(id, currentAccountService.get());
        conversation.setArchivedAt(Instant.now());
    }

    @Transactional
    public void markRead(UUID id) {
        requireParticipant(id);
        UUID userId = currentAccountService.get().getId();
        receiptRepository.findAllByRecipient_Id(userId).stream()
                .filter(receipt -> receipt.getMessage().getConversation().getId().equals(id))
                .filter(receipt -> receipt.getStatus() != ReceiptStatus.READ)
                .forEach(receipt -> {
                    receipt.setDeliveredAt(receipt.getDeliveredAt() == null ? Instant.now() : receipt.getDeliveredAt());
                    receipt.setReadAt(Instant.now());
                    receipt.setStatus(ReceiptStatus.READ);
                    Map<String, Object> event = new LinkedHashMap<>();
                    event.put("messageId", receipt.getMessage().getId());
                    event.put("recipientId", userId);
                    event.put("status", receipt.getStatus());
                    event.put("deliveredAt", receipt.getDeliveredAt());
                    event.put("readAt", receipt.getReadAt());
                    streamEventService.publish(id, "receipt.read", event);
                });
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> participants(UUID id) {
        requireParticipant(id);
        return participantRepository.findAllByConversation_IdOrderByCreatedAtAsc(id).stream()
                .map(this::participantDetails)
                .toList();
    }

    @Transactional
    public List<Map<String, Object>> addParticipants(UUID id, ApiDtos.ParticipantsRequest request) {
        Account caller = currentAccountService.get();
        Conversation conversation = requireOwnerOrAdmin(id, caller);
        if (!hasRole(caller, "ADMIN") && !isOwner(conversation, caller)) {
            throw new AccessDeniedException("Only an administrator or group teacher can add participants");
        }
        List<Map<String, Object>> added = new ArrayList<>();
        for (UUID userId : request.userIds().stream().distinct().toList()) {
            Account account = getAccount(userId);
            ConversationRole role = request.role() == null ? resolveConversationRole(account) : request.role();
            validateGlobalRole(account, role);
            if (!participantRepository.existsByConversation_IdAndUser_Id(id, userId)) {
                added.add(participantDetails(participantRepository.save(
                        new ConversationParticipant(account, conversation, role))));
            }
        }
        return added;
    }

    @Transactional
    public Map<String, Object> updateParticipantRole(UUID id, UUID userId, ConversationRole role) {
        Account caller = currentAccountService.get();
        Conversation conversation = requireOwnerOrAdmin(id, caller);
        if (!hasRole(caller, "ADMIN") && !isOwner(conversation, caller)) {
            throw new AccessDeniedException("Only an administrator or group teacher can change roles");
        }
        List<ConversationParticipant> memberships = participantRepository
                .findAllByConversation_IdAndUser_Id(id, userId);
        if (memberships.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Participant not found");
        }
        Account target = getAccount(userId);
        validateGlobalRole(target, role);
        memberships.get(0).setRole(role);
        return participantDetails(memberships.get(0));
    }

    @Transactional
    public void removeParticipant(UUID id, UUID userId) {
        Account caller = currentAccountService.get();
        Conversation conversation = caller.getId().equals(userId)
                ? requireParticipant(id)
                : requireOwnerOrAdmin(id, caller);
        if (!caller.getId().equals(userId) && !hasRole(caller, "ADMIN") && !isOwner(conversation, caller)) {
            throw new AccessDeniedException("Not allowed to remove this participant");
        }
        if (!participantRepository.existsByConversation_IdAndUser_Id(id, userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Participant not found");
        }
        participantRepository.deleteByConversation_IdAndUser_Id(id, userId);
    }

    public Conversation requireParticipant(UUID id) {
        Account caller = currentAccountService.get();
        Conversation conversation = conversationRepository.findById(id)
                .orElseThrow(() -> new AccessDeniedException("Not a conversation participant"));
        if (conversation.getArchivedAt() != null
                || !participantRepository.existsByConversation_IdAndUser_Id(id, caller.getId())) {
            throw new AccessDeniedException("Not a conversation participant");
        }
        return conversation;
    }

    private Map<String, Object> details(Conversation conversation) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", conversation.getId());
        result.put("type", conversation.getType());
        result.put("title", conversation.getTitle());
        result.put("createdAt", conversation.getCreatedAt());
        result.put("participants", participantRepository.findAllByConversation_IdOrderByCreatedAtAsc(
                        conversation.getId())
                .stream().map(this::participantDetails).toList());
        return result;
    }

    private Map<String, Object> participantDetails(ConversationParticipant participant) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("account", com.flexisaf.secure_school_chat.dto.AccountSummary.from(participant.getUser()));
        result.put("role", participant.getRole());
        result.put("joinedAt", participant.getCreatedAt());
        return result;
    }

    private Account getAccount(UUID id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown participant"));
    }

    private ConversationRole resolveConversationRole(Account account) {
        for (UserRole userRole : userRoleRepository.findAllByUser_Id(account.getId())) {
            try {
                return ConversationRole.valueOf(userRole.getRole().getName().toUpperCase());
            } catch (IllegalArgumentException ignored) {
                // Continue: unrelated global roles do not map to conversation roles.
            }
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Account has no conversation role");
    }

    private void validateGlobalRole(Account account, ConversationRole conversationRole) {
        if (!hasRole(account, conversationRole.name())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Conversation role is not assigned globally");
        }
    }

    private boolean hasRole(Account account, String... names) {
        return userRoleRepository.findAllByUser_Id(account.getId()).stream()
                .map(UserRole::getRole)
                .anyMatch(role -> java.util.Arrays.stream(names)
                        .anyMatch(name -> role.getName().equalsIgnoreCase(name)));
    }

    private void requireRole(Account account, String... names) {
        if (!hasRole(account, names)) {
            throw new AccessDeniedException("Insufficient role");
        }
    }

    private boolean isOwner(Conversation conversation, Account account) {
        return participantRepository.findAllByConversation_IdAndUser_Id(
                        conversation.getId(), account.getId()).stream()
                .anyMatch(participant -> participant.getRole() == ConversationRole.TEACHER
                        || participant.getRole() == ConversationRole.ADMIN);
    }

    private Instant lastActivity(Conversation conversation) {
        return messageRepository.findTopByConversation_IdOrderByCreatedAtDesc(conversation.getId())
                .map(message -> message.getCreatedAt())
                .orElse(conversation.getCreatedAt());
    }

    private Conversation requireOwnerOrAdmin(UUID id, Account account) {
        Conversation conversation = conversationRepository.findById(id)
                .orElseThrow(() -> new AccessDeniedException("Not allowed to manage this conversation"));
        if (!hasRole(account, "ADMIN")
                && (!participantRepository.existsByConversation_IdAndUser_Id(id, account.getId())
                || !isOwner(conversation, account))) {
            throw new AccessDeniedException("Only the conversation teacher or an administrator can manage it");
        }
        return conversation;
    }
}
