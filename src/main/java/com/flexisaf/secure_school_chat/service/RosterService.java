package com.flexisaf.secure_school_chat.service;

import com.flexisaf.secure_school_chat.dto.AccountSummary;
import com.flexisaf.secure_school_chat.dto.ApiDtos;
import com.flexisaf.secure_school_chat.exception.DuplicateResourceException;
import com.flexisaf.secure_school_chat.model.Account;
import com.flexisaf.secure_school_chat.model.ClassMembership;
import com.flexisaf.secure_school_chat.model.GuardianLink;
import com.flexisaf.secure_school_chat.model.SchoolClass;
import com.flexisaf.secure_school_chat.repository.AccountRepository;
import com.flexisaf.secure_school_chat.repository.ClassMembershipRepository;
import com.flexisaf.secure_school_chat.repository.GuardianLinkRepository;
import com.flexisaf.secure_school_chat.repository.SchoolClassRepository;
import com.flexisaf.secure_school_chat.repository.UserRoleRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RosterService {
    private final SchoolClassRepository schoolClassRepository;
    private final ClassMembershipRepository membershipRepository;
    private final GuardianLinkRepository guardianLinkRepository;
    private final AccountRepository accountRepository;
    private final UserRoleRepository userRoleRepository;
    private final CurrentAccountService currentAccountService;
    private final DirectConversationPolicy directPolicy;

    public RosterService(
            SchoolClassRepository schoolClassRepository,
            ClassMembershipRepository membershipRepository,
            GuardianLinkRepository guardianLinkRepository,
            AccountRepository accountRepository,
            UserRoleRepository userRoleRepository,
            CurrentAccountService currentAccountService,
            DirectConversationPolicy directPolicy) {
        this.schoolClassRepository = schoolClassRepository;
        this.membershipRepository = membershipRepository;
        this.guardianLinkRepository = guardianLinkRepository;
        this.accountRepository = accountRepository;
        this.userRoleRepository = userRoleRepository;
        this.currentAccountService = currentAccountService;
        this.directPolicy = directPolicy;
    }

    @Transactional
    public Map<String, Object> createClass(ApiDtos.SchoolClassCreateRequest request) {
        requireAdmin();
        if (schoolClassRepository.findByNameAndTerm(request.name().trim(), request.term()).isPresent()) {
            throw new DuplicateResourceException("CLASS", "A class with this name and term already exists");
        }
        return classDetails(schoolClassRepository.save(
                new SchoolClass(request.name().trim(), request.term())));
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listClasses() {
        requireAdmin();
        return schoolClassRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::classDetails)
                .toList();
    }

    @Transactional
    public Map<String, Object> addMember(UUID classId, ApiDtos.ClassMemberCreateRequest request) {
        requireAdmin();
        SchoolClass schoolClass = findClass(classId);
        Account account = findAccount(request.userId());
        String requiredGlobalRole = request.role().name();
        if (!userRoleRepository.findAllByUser_Id(account.getId()).stream()
                .map(userRole -> userRole.getRole().getName())
                .anyMatch(role -> role.equalsIgnoreCase(requiredGlobalRole))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Account is missing the required global role");
        }
        if (membershipRepository.existsBySchoolClass_IdAndUser_Id(classId, account.getId())) {
            throw new DuplicateResourceException("CLASS_MEMBERSHIP", "User is already a class member");
        }
        return membershipDetails(membershipRepository.save(
                new ClassMembership(schoolClass, account, request.role())));
    }

    @Transactional
    public void removeMember(UUID classId, UUID userId) {
        requireAdmin();
        findClass(classId);
        ClassMembership membership = membershipRepository.findBySchoolClass_IdAndUser_Id(classId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Class membership not found"));
        membershipRepository.delete(membership);
    }

    @Transactional
    public Map<String, Object> linkGuardian(ApiDtos.GuardianLinkCreateRequest request) {
        requireAdmin();
        Account parent = findAccount(request.parentId());
        Account student = findAccount(request.studentId());
        if (!hasGlobalRole(parent, "PARENT") || !hasGlobalRole(student, "STUDENT")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Guardian must have PARENT and student must have STUDENT global role");
        }
        if (guardianLinkRepository.existsByParent_IdAndStudent_Id(parent.getId(), student.getId())) {
            throw new DuplicateResourceException("GUARDIAN_LINK", "Guardian link already exists");
        }
        return guardianDetails(guardianLinkRepository.save(new GuardianLink(parent, student)));
    }

    @Transactional
    public void unlinkGuardian(UUID id) {
        requireAdmin();
        GuardianLink link = guardianLinkRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Guardian link not found"));
        guardianLinkRepository.delete(link);
    }

    @Transactional(readOnly = true)
    public List<AccountSummary> contacts() {
        Account caller = currentAccountService.get();
        List<AccountSummary> contacts = new ArrayList<>();
        for (Account candidate : accountRepository.findAllByIsActiveTrue()) {
            if (candidate.getId().equals(caller.getId())) {
                continue;
            }
            if (directPolicy.evaluate(caller, candidate).allowed()) {
                contacts.add(AccountSummary.from(candidate));
            }
        }
        return contacts;
    }

    private void requireAdmin() {
        Account caller = currentAccountService.get();
        boolean admin = userRoleRepository.findAllByUser_Id(caller.getId()).stream()
                .map(userRole -> userRole.getRole().getName())
                .anyMatch("ADMIN"::equalsIgnoreCase);
        if (!admin) {
            throw new AccessDeniedException("Administrator role is required");
        }
    }

    private boolean hasGlobalRole(Account account, String expected) {
        return userRoleRepository.findAllByUser_Id(account.getId()).stream()
                .map(userRole -> userRole.getRole().getName())
                .anyMatch(expected::equalsIgnoreCase);
    }

    private SchoolClass findClass(UUID id) {
        return schoolClassRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Class not found"));
    }

    private Account findAccount(UUID id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    private Map<String, Object> classDetails(SchoolClass schoolClass) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", schoolClass.getId());
        result.put("name", schoolClass.getName());
        result.put("term", schoolClass.getTerm());
        result.put("active", schoolClass.getActive());
        result.put("createdAt", schoolClass.getCreatedAt());
        result.put("memberCount", membershipRepository.countBySchoolClass_Id(schoolClass.getId()));
        return result;
    }

    private Map<String, Object> membershipDetails(ClassMembership membership) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", membership.getId());
        result.put("classId", membership.getSchoolClass().getId());
        result.put("user", AccountSummary.from(membership.getUser()));
        result.put("role", membership.getRole());
        result.put("createdAt", membership.getCreatedAt());
        return result;
    }

    private Map<String, Object> guardianDetails(GuardianLink link) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", link.getId());
        result.put("parent", AccountSummary.from(link.getParent()));
        result.put("student", AccountSummary.from(link.getStudent()));
        result.put("createdAt", link.getCreatedAt());
        return result;
    }
}
