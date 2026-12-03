package com.flexisaf.secure_school_chat.repository;

import com.flexisaf.secure_school_chat.model.SchoolClass;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SchoolClassRepository extends JpaRepository<SchoolClass, UUID> {
    List<SchoolClass> findAllByOrderByCreatedAtDesc();

    Optional<SchoolClass> findByNameAndTerm(String name, String term);
}
