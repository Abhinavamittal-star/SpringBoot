package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {
    Optional<Developer> findByEmail(String email);

    boolean existsByEmailIgnoreCaseOrPhoneNumber(String email, String phoneNumber);

    @Query("""
            SELECT CASE WHEN COUNT(d) > 0 THEN true ELSE false END
            FROM Developer d
            WHERE d.developerId <> :developerId
              AND (LOWER(d.email) = LOWER(:email) OR d.phoneNumber = :phoneNumber)
            """)
    boolean existsDuplicateForOtherDeveloper(
            @Param("developerId") Long developerId,
            @Param("email") String email,
            @Param("phoneNumber") String phoneNumber);

    @Query("""
            SELECT DISTINCT d
            FROM Developer d JOIN d.skills skill
            WHERE LOWER(skill.name) = LOWER(:skillName)
            """)
    List<Developer> getDeveloperBySkill(@Param("skillName") String skill);
}
