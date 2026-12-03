package com.flexisaf.secure_school_chat.service;

import com.flexisaf.secure_school_chat.model.Account;

public interface DirectConversationPolicy {
    enum Reason {
        ALLOWED,
        SELF,
        INACTIVE_ACCOUNT,
        TARGET_NOT_FOUND,
        NO_ROSTER_RELATIONSHIP
    }

    record Decision(boolean allowed, Reason reason) {}

    Decision evaluate(Account initiator, Account target);
}
