package com.flexisaf.secure_school_chat.repository;

import com.flexisaf.secure_school_chat.model.Account;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountRepository extends JpaRepository<Account, UUID> {
    Optional<Account> findByEmail(String email);

    Optional<Account> findByEmailAndIsActiveTrue(String email);

    boolean existsByEmail(String email);

    List<Account> findAllByIsActive(boolean isActive);

    List<Account> findAllByIsActiveTrue();

    Page<Account> findAllByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String username, String email, Pageable pageable);
}