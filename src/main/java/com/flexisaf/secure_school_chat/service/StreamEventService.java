package com.flexisaf.secure_school_chat.service;

import com.flexisaf.secure_school_chat.model.ConversationParticipant;
import com.flexisaf.secure_school_chat.repository.ConversationParticipantRepository;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
public class StreamEventService {
    private record Subscription(UUID conversationId, SseEmitter emitter) {}

    private final ConcurrentHashMap<UUID, CopyOnWriteArrayList<Subscription>> subscriptions =
            new ConcurrentHashMap<>();
    private final ConversationParticipantRepository participantRepository;

    public StreamEventService(ConversationParticipantRepository participantRepository) {
        this.participantRepository = participantRepository;
    }

    public SseEmitter subscribe(UUID accountId, UUID conversationId) {
        SseEmitter emitter = new SseEmitter(0L);
        Subscription subscription = new Subscription(conversationId, emitter);
        subscriptions.computeIfAbsent(accountId, ignored -> new CopyOnWriteArrayList<>()).add(subscription);
        Runnable remove = () -> remove(accountId, subscription);
        emitter.onCompletion(remove);
        emitter.onTimeout(() -> {
            remove.run();
            emitter.complete();
        });
        emitter.onError(ignored -> remove.run());
        try {
            emitter.send(SseEmitter.event().name("connected").data("connected"));
        } catch (IOException ex) {
            remove.run();
            emitter.completeWithError(ex);
        }
        return emitter;
    }

    public void publish(UUID conversationId, String eventName, Object payload) {
        participantRepository.findAllByConversation_Id(conversationId, PageRequest.of(0, 1000))
                .getContent().stream()
                .map(ConversationParticipant::getUser)
                .map(account -> subscriptions.get(account.getId()))
                .filter(java.util.Objects::nonNull)
                .flatMap(java.util.Collection::stream)
                .filter(subscription -> subscription.conversationId() == null
                        || subscription.conversationId().equals(conversationId))
                .forEach(subscription -> send(subscription, eventName, payload));
    }

    private void send(Subscription subscription, String eventName, Object payload) {
        try {
            subscription.emitter().send(SseEmitter.event().name(eventName).data(payload));
        } catch (IOException ex) {
            subscription.emitter().completeWithError(ex);
        }
    }

    private void remove(UUID accountId, Subscription subscription) {
        CopyOnWriteArrayList<Subscription> accountSubscriptions = subscriptions.get(accountId);
        if (accountSubscriptions != null) {
            accountSubscriptions.remove(subscription);
            if (accountSubscriptions.isEmpty()) {
                subscriptions.remove(accountId, accountSubscriptions);
            }
        }
    }
}
