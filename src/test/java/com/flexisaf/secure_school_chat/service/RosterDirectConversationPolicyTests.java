package com.flexisaf.secure_school_chat.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.flexisaf.secure_school_chat.model.Account;
import com.flexisaf.secure_school_chat.model.Role;
import com.flexisaf.secure_school_chat.model.UserRole;
import com.flexisaf.secure_school_chat.repository.RosterRepository;
import com.flexisaf.secure_school_chat.repository.UserRoleRepository;
import com.flexisaf.secure_school_chat.type.ClassRole;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.test.util.ReflectionTestUtils;

class RosterDirectConversationPolicyTests {
    @TestFactory
    List<DynamicTest> relationshipPolicyCases() {
        return List.of(
                test("T1-S1", "TEACHER", "STUDENT", true, true, true, false),
                test("T1-P1", "TEACHER", "PARENT", true, true, false, true),
                test("T2-P2", "TEACHER", "PARENT", true, true, false, true),
                test("S1-T1", "STUDENT", "TEACHER", true, true, true, false),
                test("P1-T1", "PARENT", "TEACHER", true, true, false, true),
                test("ADMIN-target", "STUDENT", "ADMIN", true, true, false, false),
                test("ADMIN-initiator", "ADMIN", "PARENT", true, true, false, false),
                test("T1-S3", "TEACHER", "STUDENT", false, true, false, false),
                test("T1-P2", "TEACHER", "PARENT", false, true, false, false),
                test("P1-T2", "PARENT", "TEACHER", false, true, false, false),
                test("S1-S2", "STUDENT", "STUDENT", false, true, false, false),
                test("P1-P2", "PARENT", "PARENT", false, true, false, false),
                test("P1-S1", "PARENT", "STUDENT", false, true, false, false),
                selfCase(),
                inactiveTargetCase(),
                test("inactive-class", "TEACHER", "STUDENT", false, true, false, false));
    }

    private DynamicTest test(
            String name,
            String initiatorRole,
            String targetRole,
            boolean allowed,
            boolean active,
            boolean sharedClass,
            boolean guardianRelationship) {
        return DynamicTest.dynamicTest(name, () -> {
            Account initiator = account(initiatorRole, active);
            Account target = account(targetRole, active);
            RosterRepository rosterRepository = mock(RosterRepository.class);
            UserRoleRepository userRoleRepository = mock(UserRoleRepository.class);
            when(userRoleRepository.findAllByUser_Id(initiator.getId()))
                    .thenReturn(List.of(userRole(initiator, initiatorRole)));
            when(userRoleRepository.findAllByUser_Id(target.getId()))
                    .thenReturn(List.of(userRole(target, targetRole)));
            when(rosterRepository.sharedClass(
                    eq(initiator.getId()), eq(target.getId()), eq(ClassRole.TEACHER), eq(ClassRole.STUDENT)))
                    .thenReturn(sharedClass);
            when(rosterRepository.sharedClass(
                    eq(target.getId()), eq(initiator.getId()), eq(ClassRole.TEACHER), eq(ClassRole.STUDENT)))
                    .thenReturn(sharedClass);
            when(rosterRepository.teachesChildOf(
                    eq(initiator.getId()), eq(target.getId()), eq(ClassRole.TEACHER), eq(ClassRole.STUDENT)))
                    .thenReturn(guardianRelationship);
            when(rosterRepository.teachesChildOf(
                    eq(target.getId()), eq(initiator.getId()), eq(ClassRole.TEACHER), eq(ClassRole.STUDENT)))
                    .thenReturn(guardianRelationship);

            var decision = new RosterDirectConversationPolicy(userRoleRepository, rosterRepository)
                    .evaluate(initiator, target);
            assertEquals(allowed, decision.allowed());
            assertEquals(allowed
                    ? DirectConversationPolicy.Reason.ALLOWED
                    : DirectConversationPolicy.Reason.NO_ROSTER_RELATIONSHIP, decision.reason());
        });
    }

    private DynamicTest selfCase() {
        return DynamicTest.dynamicTest("self", () -> {
            Account account = account("TEACHER", true);
            UserRoleRepository userRoles = mock(UserRoleRepository.class);
            when(userRoles.findAllByUser_Id(account.getId()))
                    .thenReturn(List.of(userRole(account, "TEACHER")));
            var decision = new RosterDirectConversationPolicy(
                    userRoles, mock(RosterRepository.class)).evaluate(account, account);
            assertEquals(new DirectConversationPolicy.Decision(
                    false, DirectConversationPolicy.Reason.SELF), decision);
        });
    }

    private DynamicTest inactiveTargetCase() {
        return DynamicTest.dynamicTest("inactive-target", () -> {
            Account teacher = account("TEACHER", true);
            Account student = account("STUDENT", false);
            UserRoleRepository userRoles = mock(UserRoleRepository.class);
            when(userRoles.findAllByUser_Id(teacher.getId()))
                    .thenReturn(List.of(userRole(teacher, "TEACHER")));
            when(userRoles.findAllByUser_Id(student.getId()))
                    .thenReturn(List.of(userRole(student, "STUDENT")));
            var decision = new RosterDirectConversationPolicy(
                    userRoles, mock(RosterRepository.class)).evaluate(teacher, student);
            assertEquals(new DirectConversationPolicy.Decision(
                    false, DirectConversationPolicy.Reason.INACTIVE_ACCOUNT), decision);
        });
    }

    private Account account(String role, boolean active) {
        Account account = new Account();
        ReflectionTestUtils.setField(account, "id", UUID.randomUUID());
        account.setIsActive(active);
        return account;
    }

    private UserRole userRole(Account account, String role) {
        return new UserRole(account, new Role(role));
    }
}
