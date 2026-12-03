package com.flexisaf.secure_school_chat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.flexisaf.secure_school_chat.controller.RosterController;
import com.flexisaf.secure_school_chat.controller.UserController;
import com.flexisaf.secure_school_chat.dto.AccountSummary;
import com.flexisaf.secure_school_chat.dto.ApiDtos;
import com.flexisaf.secure_school_chat.dto.response.ApiResponse;
import com.flexisaf.secure_school_chat.exception.DirectMessageNotAllowedException;
import com.flexisaf.secure_school_chat.exception.GlobalExceptionHandler;
import com.flexisaf.secure_school_chat.model.Account;
import com.flexisaf.secure_school_chat.model.SchoolClass;
import com.flexisaf.secure_school_chat.repository.AccountRepository;
import com.flexisaf.secure_school_chat.repository.ClassMembershipRepository;
import com.flexisaf.secure_school_chat.repository.SchoolClassRepository;
import com.flexisaf.secure_school_chat.repository.UserRoleRepository;
import com.flexisaf.secure_school_chat.service.ConversationService;
import com.flexisaf.secure_school_chat.service.DirectConversationPolicy;
import com.flexisaf.secure_school_chat.service.MessageService;
import com.flexisaf.secure_school_chat.type.ConversationType;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.util.ReflectionTestUtils;

@SpringBootTest
@Transactional
class RosterRoutingIntegrationTests {
    @Autowired private AccountRepository accountRepository;
    @Autowired private SchoolClassRepository schoolClassRepository;
    @Autowired private ClassMembershipRepository classMembershipRepository;
    @Autowired private UserRoleRepository userRoleRepository;
    @Autowired private ConversationService conversationService;
    @Autowired private MessageService messageService;
    @Autowired private UserController userController;
    @Autowired private RosterController rosterController;
    @Autowired private GlobalExceptionHandler exceptionHandler;
    @Autowired private DirectConversationPolicy directPolicy;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void duplicateDirectMessageCreationReturnsTheExistingConversation() {
        Account teacher = find("t1@example.org");
        Account student = find("s1@example.org");
        authenticate(teacher);

        var request = new ApiDtos.ConversationCreateRequest(
                ConversationType.DIRECT, "Class A", List.of(student.getId()));
        Map<String, Object> first = conversationService.create(request);
        Map<String, Object> second = conversationService.create(request);

        assertEquals(first.get("id"), second.get("id"));
    }

    @Test
    void sendingDirectMessageIsDeniedAfterStudentLeavesClass() {
        Account teacher = find("t1@example.org");
        Account student = find("s1@example.org");
        authenticate(teacher);
        Map<String, Object> created = conversationService.create(new ApiDtos.ConversationCreateRequest(
                ConversationType.DIRECT, "Class A", List.of(student.getId())));
        UUID conversationId = (UUID) created.get("id");
        SchoolClass classA = schoolClassRepository.findByNameAndTerm("Class A", "2026-2027").orElseThrow();
        classMembershipRepository.deleteBySchoolClass_IdAndUser_Id(classA.getId(), student.getId());

        DirectMessageNotAllowedException error = assertThrows(
                DirectMessageNotAllowedException.class,
                () -> messageService.send(
                        conversationId,
                        "after-roster-change",
                        new ApiDtos.SendMessageRequest("Hello", null, null)));
        assertEquals(DirectConversationPolicy.Reason.NO_ROSTER_RELATIONSHIP, error.getReason());
        var response = exceptionHandler.onDirectMessageDenied(error);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals("DIRECT_MESSAGE_NOT_ALLOWED", response.getBody().code());
    }

    @Test
    void inactiveClassDoesNotAuthorizeDirectMessages() {
        SchoolClass classB = schoolClassRepository.findByNameAndTerm("Class B", "2026-2027").orElseThrow();
        ReflectionTestUtils.setField(classB, "active", false);

        var decision = directPolicy.evaluate(find("t2@example.org"), find("s3@example.org"));

        assertFalse(decision.allowed());
        assertEquals(DirectConversationPolicy.Reason.NO_ROSTER_RELATIONSHIP, decision.reason());
    }

    @Test
    void contactsMatchRosterPolicyForEverySeededAccount() {
        Map<String, List<String>> expected = Map.of(
                "admin@example.org", List.of(
                        "t1@example.org", "t2@example.org", "s1@example.org", "s2@example.org",
                        "s3@example.org", "p1@example.org", "p2@example.org"),
                "t1@example.org", List.of("admin@example.org", "s1@example.org", "s2@example.org", "p1@example.org"),
                "t2@example.org", List.of("admin@example.org", "s3@example.org", "p2@example.org"),
                "s1@example.org", List.of("admin@example.org", "t1@example.org"),
                "s2@example.org", List.of("admin@example.org", "t1@example.org"),
                "s3@example.org", List.of("admin@example.org", "t2@example.org"),
                "p1@example.org", List.of("admin@example.org", "t1@example.org"),
                "p2@example.org", List.of("admin@example.org", "t2@example.org"));

        expected.forEach((email, expectedEmails) -> {
            Account caller = find(email);
            authenticate(caller);
            @SuppressWarnings("unchecked")
            List<AccountSummary> contactSummaries =
                    (List<AccountSummary>) userController.contacts().getBody().details();
            List<String> actualEmails = contactSummaries.stream().map(AccountSummary::email).sorted().toList();
            var expectedContactEmails = new java.util.HashSet<>(expectedEmails);
            boolean adminCaller = userRoleRepository.findAllByUser_Id(caller.getId()).stream()
                    .anyMatch(userRole -> userRole.getRole().getName().equalsIgnoreCase("ADMIN"));
            accountRepository.findAllByIsActiveTrue().stream()
                    .filter(candidate -> !candidate.getId().equals(caller.getId()))
                    .filter(candidate -> adminCaller
                            || userRoleRepository.findAllByUser_Id(candidate.getId()).stream()
                                    .anyMatch(userRole ->
                                            userRole.getRole().getName().equalsIgnoreCase("ADMIN")))
                    .map(Account::getEmail)
                    .forEach(expectedContactEmails::add);
            assertEquals(expectedContactEmails.stream().sorted().toList(), actualEmails, email);

            List<String> policyEmails = accountRepository.findAllByIsActiveTrue().stream()
                    .filter(candidate -> !candidate.getId().equals(caller.getId()))
                    .filter(candidate -> directPolicy.evaluate(caller, candidate).allowed())
                    .map(Account::getEmail)
                    .sorted()
                    .toList();
            assertEquals(policyEmails, actualEmails, "Contacts must match policy for " + email);
        });
    }

    @Test
    void nonAdminReceivesForbiddenFromRosterEndpoint() {
        authenticate(find("t1@example.org"));
        AccessDeniedException error = assertThrows(
                AccessDeniedException.class,
                () -> rosterController.createClass(new ApiDtos.SchoolClassCreateRequest("Unauthorized", "2026")));
        var response = exceptionHandler.onAccessDenied(error);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals("FORBIDDEN", response.getBody().code());
    }

    private Account find(String email) {
        return accountRepository.findByEmail(email).orElseThrow();
    }

    private void authenticate(Account account) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(account.getId(), null, List.of()));
    }
}
