package com.flexisaf.secure_school_chat.service;

public interface PasswordRecoveryProvider {
    void sendRecoveryToken(String email, String token);
}
