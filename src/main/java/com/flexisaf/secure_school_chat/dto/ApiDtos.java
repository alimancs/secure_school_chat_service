package com.flexisaf.secure_school_chat.dto;

import com.flexisaf.secure_school_chat.type.ConversationRole;
import com.flexisaf.secure_school_chat.type.ConversationType;
import com.flexisaf.secure_school_chat.type.ClassRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

public final class ApiDtos {
    private ApiDtos() {}

    public record PasswordRecoveryRequest(@NotBlank @Email String email) {}
    public record PasswordResetRequest(
            @NotBlank String token,
            @NotBlank @Size(min = 8, max = 100) String password) {}
    public record AccountUpdateRequest(
            @Size(min = 5, max = 50) String username,
            @Email String email) {}
    public record RolesUpdateRequest(List<@NotBlank String> add, List<@NotBlank String> remove) {}
    public record RolesByEmailUpdateRequest(
            @NotBlank @Email String email,
            List<@NotBlank String> add,
            List<@NotBlank String> remove) {}
    public record BootstrapAdminRequest(@NotBlank @Email String email) {}
    public record ConversationCreateRequest(
            ConversationType type,
            @NotBlank @Size(max = 255) String title,
            @NotEmpty List<UUID> participantIds) {}
    public record ConversationUpdateRequest(
            @Size(max = 255) String title,
            ConversationType type) {}
    public record ParticipantsRequest(
            @NotEmpty List<UUID> userIds,
            ConversationRole role) {}
    public record ParticipantRoleRequest(@NotNull ConversationRole role) {}
    public record SchoolClassCreateRequest(
            @NotBlank @Size(max = 255) String name,
            @Size(max = 100) String term) {}
    public record ClassMemberCreateRequest(@NotNull UUID userId, @NotNull ClassRole role) {}
    public record GuardianLinkCreateRequest(
            @NotNull UUID parentId,
            @NotNull UUID studentId) {}
    public record SendMessageRequest(
            @NotBlank @Size(max = 10000) String body,
            List<UUID> attachmentIds,
            UUID replyToId) {}
    public record ReceiptBatchRequest(@NotEmpty List<UUID> messageIds) {}
    public record AttachmentPresignRequest(
            @NotBlank @Size(max = 255) String fileName,
            @NotBlank @Size(max = 255) String mediaType,
            @Min(1) long byteLen) {}
}
