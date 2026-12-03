package com.flexisaf.secure_school_chat.repository;

import com.flexisaf.secure_school_chat.model.ClassMembership;
import com.flexisaf.secure_school_chat.type.ClassRole;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RosterRepository extends JpaRepository<ClassMembership, UUID> {
    @Query("""
            select case when count(teacherMembership) > 0 then true else false end
            from ClassMembership teacherMembership, ClassMembership studentMembership
            where teacherMembership.schoolClass.id = studentMembership.schoolClass.id
              and teacherMembership.user.id = :teacherId
              and studentMembership.user.id = :studentId
              and teacherMembership.role = :teacherRole
              and studentMembership.role = :studentRole
              and teacherMembership.schoolClass.active = true
            """)
    boolean sharedClass(
            @Param("teacherId") UUID teacherId,
            @Param("studentId") UUID studentId,
            @Param("teacherRole") ClassRole teacherRole,
            @Param("studentRole") ClassRole studentRole);

    @Query("""
            select case when count(teacherMembership) > 0 then true else false end
            from GuardianLink guardianLink, ClassMembership teacherMembership,
                 ClassMembership studentMembership
            where guardianLink.parent.id = :parentId
              and guardianLink.student.id = studentMembership.user.id
              and teacherMembership.schoolClass.id = studentMembership.schoolClass.id
              and teacherMembership.user.id = :teacherId
              and teacherMembership.role = :teacherRole
              and studentMembership.role = :studentRole
              and teacherMembership.schoolClass.active = true
            """)
    boolean teachesChildOf(
            @Param("teacherId") UUID teacherId,
            @Param("parentId") UUID parentId,
            @Param("teacherRole") ClassRole teacherRole,
            @Param("studentRole") ClassRole studentRole);
}
