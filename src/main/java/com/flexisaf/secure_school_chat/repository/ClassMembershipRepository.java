package com.flexisaf.secure_school_chat.repository;

import com.flexisaf.secure_school_chat.model.ClassMembership;
import com.flexisaf.secure_school_chat.type.ClassRole;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClassMembershipRepository extends JpaRepository<ClassMembership, UUID> {
    boolean existsBySchoolClass_IdAndUser_Id(UUID classId, UUID userId);

    Optional<ClassMembership> findBySchoolClass_IdAndUser_Id(UUID classId, UUID userId);

    List<ClassMembership> findAllBySchoolClass_IdOrderByCreatedAtAsc(UUID classId);

    List<ClassMembership> findAllByUser_IdAndRoleAndSchoolClass_ActiveTrue(UUID userId, ClassRole role);

    long countBySchoolClass_Id(UUID classId);

    void deleteBySchoolClass_IdAndUser_Id(UUID classId, UUID userId);
}
