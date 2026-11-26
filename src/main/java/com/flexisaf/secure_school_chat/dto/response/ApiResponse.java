package com.flexisaf.secure_school_chat.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        String code,
        String message,
        T details,
        Instant timestamp
) {

    public static <T> ApiResponse<T> ok(String code, String message, T details) {
        return new ApiResponse<>(code, message, details, Instant.now());
    }

    public static <T> ApiResponse<T> error(String code, String message, T details) {
        return new ApiResponse<>(code, message, details, Instant.now());
    }
}