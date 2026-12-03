package com.flexisaf.secure_school_chat.repository;

import com.flexisaf.secure_school_chat.model.Role;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {
    Optional<Role> findByName(String name);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Role> findByNameIgnoreCase(String name);


    boolean existsByName(String name);
}
