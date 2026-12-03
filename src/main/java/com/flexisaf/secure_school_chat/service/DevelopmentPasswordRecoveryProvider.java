package com.flexisaf.secure_school_chat.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!prod")
public class DevelopmentPasswordRecoveryProvider implements PasswordRecoveryProvider {
    private final Map<String, String> deliverySink = new ConcurrentHashMap<>();

    @Override
    public void sendRecoveryToken(String email, String token) {
        deliverySink.put(email, token);
    }

    public String takeDeliveredToken(String email) {
        return deliverySink.remove(email);
    }
}
