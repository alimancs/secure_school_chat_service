package com.flexisaf.secure_school_chat.exception;

import com.flexisaf.secure_school_chat.service.DirectConversationPolicy;

public class DirectMessageNotAllowedException extends RuntimeException {
    private final DirectConversationPolicy.Reason reason;

    public DirectMessageNotAllowedException(DirectConversationPolicy.Reason reason) {
        super("Direct messages are not allowed between these accounts");
        this.reason = reason;
    }

    public DirectConversationPolicy.Reason getReason() {
        return reason;
    }
}
