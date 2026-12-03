package com.flexisaf.secure_school_chat.service;

import com.flexisaf.secure_school_chat.model.Account;
import com.flexisaf.secure_school_chat.model.ClassMembership;
import com.flexisaf.secure_school_chat.model.GuardianLink;
import com.flexisaf.secure_school_chat.model.Role;
import com.flexisaf.secure_school_chat.model.SchoolClass;
import com.flexisaf.secure_school_chat.model.UserRole;
import com.flexisaf.secure_school_chat.repository.AccountRepository;
import com.flexisaf.secure_school_chat.repository.ClassMembershipRepository;
import com.flexisaf.secure_school_chat.repository.GuardianLinkRepository;
import com.flexisaf.secure_school_chat.repository.RoleRepository;
import com.flexisaf.secure_school_chat.repository.SchoolClassRepository;
import com.flexisaf.secure_school_chat.repository.UserRoleRepository;
import com.flexisaf.secure_school_chat.type.ClassRole;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DevRosterSeedService {
    public static final String PASSWORD = "SchoolChatDev!2026";

    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final ClassMembershipRepository membershipRepository;
    private final GuardianLinkRepository guardianLinkRepository;
    private final PasswordEncoder passwordEncoder;

    public DevRosterSeedService(
            AccountRepository accountRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            SchoolClassRepository schoolClassRepository,
            ClassMembershipRepository membershipRepository,
            GuardianLinkRepository guardianLinkRepository,
            PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.membershipRepository = membershipRepository;
        this.guardianLinkRepository = guardianLinkRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void seed() {
        Map<String, Account> users = new LinkedHashMap<>();
        users.put("admin@example.org", account("admin", "admin@example.org", "ADMIN"));
        users.put("t1@example.org", account("teacher-t1", "t1@example.org", "TEACHER"));
        users.put("t2@example.org", account("teacher-t2", "t2@example.org", "TEACHER"));
        users.put("s1@example.org", account("student-s1", "s1@example.org", "STUDENT"));
        users.put("s2@example.org", account("student-s2", "s2@example.org", "STUDENT"));
        users.put("s3@example.org", account("student-s3", "s3@example.org", "STUDENT"));
        users.put("p1@example.org", account("parent-p1", "p1@example.org", "PARENT"));
        users.put("p2@example.org", account("parent-p2", "p2@example.org", "PARENT"));

        SchoolClass classA = schoolClass("Class A", "2026-2027");
        SchoolClass classB = schoolClass("Class B", "2026-2027");
        addMembership(classA, users.get("t1@example.org"), ClassRole.TEACHER);
        addMembership(classA, users.get("s1@example.org"), ClassRole.STUDENT);
        addMembership(classA, users.get("s2@example.org"), ClassRole.STUDENT);
        addMembership(classB, users.get("t2@example.org"), ClassRole.TEACHER);
        addMembership(classB, users.get("s3@example.org"), ClassRole.STUDENT);
        addGuardian(users.get("p1@example.org"), users.get("s1@example.org"));
        addGuardian(users.get("p2@example.org"), users.get("s3@example.org"));
    }

    private Account account(String username, String email, String roleName) {
        Account account = accountRepository.findByEmail(email).orElseGet(() -> {
            Account created = new Account();
            created.setUsername(username);
            created.setEmail(email);
            created.setIsActive(true);
            created.setPasswordHash(passwordEncoder.encode(PASSWORD));
            return accountRepository.save(created);
        });
        if (!userRoleRepository.findAllByUser_Id(account.getId()).stream()
                .anyMatch(userRole -> userRole.getRole().getName().equalsIgnoreCase(roleName))) {
            Role role = roleRepository.findByNameIgnoreCase(roleName)
                    .orElseGet(() -> roleRepository.save(new Role(roleName)));
            userRoleRepository.save(new UserRole(account, role));
        }
        return account;
    }

    private SchoolClass schoolClass(String name, String term) {
        return schoolClassRepository.findByNameAndTerm(name, term)
                .orElseGet(() -> schoolClassRepository.save(new SchoolClass(name, term)));
    }

    private void addMembership(SchoolClass schoolClass, Account account, ClassRole role) {
        if (!membershipRepository.existsBySchoolClass_IdAndUser_Id(schoolClass.getId(), account.getId())) {
            membershipRepository.save(new ClassMembership(schoolClass, account, role));
        }
    }

    private void addGuardian(Account parent, Account student) {
        if (!guardianLinkRepository.existsByParent_IdAndStudent_Id(parent.getId(), student.getId())) {
            guardianLinkRepository.save(new GuardianLink(parent, student));
        }
    }
}
