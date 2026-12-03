package com.flexisaf.secure_school_chat.repository;

import com.flexisaf.secure_school_chat.model.UserRole;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, UUID> {
    List<UserRole> findAllByUser_Id(UUID accountId);

    List<UserRole> findAllByRole_Id(UUID roleId);

    List<UserRole> findAllByUser_IdAndRole_Id(UUID accountId, UUID roleId);

    List<UserRole> findAllByRole_Name(String roleName);

    boolean existsByUser_IdAndRole_Id(UUID accountId, UUID roleId);

    boolean existsByRole_Id(UUID roleId);

    long countByRole_Id(UUID roleId);

    void deleteByUser_IdAndRole_Id(UUID accountId, UUID roleId);
}
