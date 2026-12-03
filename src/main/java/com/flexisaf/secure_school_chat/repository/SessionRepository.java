package com.flexisaf.secure_school_chat.repository;

import com.flexisaf.secure_school_chat.model.Session;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

@Repository
public interface SessionRepository extends JpaRepository<Session, UUID> {
    @EntityGraph(attributePaths = "user")
    Optional<Session> findBySessionToken(String sessionToken);
    Optional<Session> findByUserId(UUID userId);
    List<Session> findAllByUserId(UUID userId);
}