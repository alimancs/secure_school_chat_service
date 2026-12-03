package com.flexisaf.secure_school_chat.repository;

import com.flexisaf.secure_school_chat.model.GuardianLink;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GuardianLinkRepository extends JpaRepository<GuardianLink, UUID> {
    boolean existsByParent_IdAndStudent_Id(UUID parentId, UUID studentId);

    List<GuardianLink> findAllByParent_Id(UUID parentId);

    List<GuardianLink> findAllByStudent_Id(UUID studentId);
}
