package com.flexisaf.secure_school_chat.service;

import com.flexisaf.secure_school_chat.model.Account;
import com.flexisaf.secure_school_chat.model.UserRole;
import com.flexisaf.secure_school_chat.repository.RosterRepository;
import com.flexisaf.secure_school_chat.repository.UserRoleRepository;
import com.flexisaf.secure_school_chat.type.ClassRole;
import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class RosterDirectConversationPolicy implements DirectConversationPolicy {
    private final UserRoleRepository userRoleRepository;
    private final RosterRepository rosterRepository;

    public RosterDirectConversationPolicy(
            UserRoleRepository userRoleRepository,
            RosterRepository rosterRepository) {
        this.userRoleRepository = userRoleRepository;
        this.rosterRepository = rosterRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Decision evaluate(Account initiator, Account target) {
        if (target == null) {
            return denied(Reason.TARGET_NOT_FOUND);
        }
        if (initiator.getId().equals(target.getId())) {
            return denied(Reason.SELF);
        }
        if (!Boolean.TRUE.equals(initiator.getIsActive())
                || !Boolean.TRUE.equals(target.getIsActive())) {
            return denied(Reason.INACTIVE_ACCOUNT);
        }

        Set<String> initiatorRoles = roles(initiator);
        Set<String> targetRoles = roles(target);
        if (initiatorRoles.contains("ADMIN") || targetRoles.contains("ADMIN")) {
            return allowed();
        }

        if (initiatorRoles.contains("TEACHER") && targetRoles.contains("STUDENT")
                && rosterRepository.sharedClass(
                        initiator.getId(), target.getId(), ClassRole.TEACHER, ClassRole.STUDENT)) {
            return allowed();
        }
        if (initiatorRoles.contains("STUDENT") && targetRoles.contains("TEACHER")
                && rosterRepository.sharedClass(
                        target.getId(), initiator.getId(), ClassRole.TEACHER, ClassRole.STUDENT)) {
            return allowed();
        }
        if (initiatorRoles.contains("TEACHER") && targetRoles.contains("PARENT")
                && rosterRepository.teachesChildOf(initiator.getId(), target.getId(),
                        ClassRole.TEACHER, ClassRole.STUDENT)) {
            return allowed();
        }
        if (initiatorRoles.contains("PARENT") && targetRoles.contains("TEACHER")
                && rosterRepository.teachesChildOf(target.getId(), initiator.getId(),
                        ClassRole.TEACHER, ClassRole.STUDENT)) {
            return allowed();
        }
        return denied(Reason.NO_ROSTER_RELATIONSHIP);
    }

    private Set<String> roles(Account account) {
        return userRoleRepository.findAllByUser_Id(account.getId()).stream()
                .map(UserRole::getRole)
                .map(role -> role.getName().toUpperCase())
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
    }

    private Decision allowed() {
        return new Decision(true, Reason.ALLOWED);
    }

    private Decision denied(Reason reason) {
        return new Decision(false, reason);
    }
}
