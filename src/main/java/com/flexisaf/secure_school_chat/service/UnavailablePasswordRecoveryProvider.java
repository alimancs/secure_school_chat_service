package com.flexisaf.secure_school_chat.service;

import org.springframework.context.annotation.Profile;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
@Profile("prod")
@ConditionalOnMissingBean(PasswordRecoveryProvider.class)
public class UnavailablePasswordRecoveryProvider implements PasswordRecoveryProvider {
    @Override
    public void sendRecoveryToken(String email, String token) {
        throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE, "Password recovery email provider is not configured");
    }
}
