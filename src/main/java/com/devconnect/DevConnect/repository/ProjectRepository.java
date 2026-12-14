package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    boolean existsByOwner_DeveloperIdAndProjectTitleIgnoreCase(
            Long ownerId,
            String projectTitle);

    boolean existsByOwner_DeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
            Long ownerId,
            String projectTitle,
            Long projectId);

    @Query("""
            SELECT DISTINCT p
            FROM Project p JOIN p.techStack skill
            WHERE LOWER(skill.name) = LOWER(:skill)
            """)
    List<Project> findDistinctBySkill(@Param("skill") String skill);

    @Query("""
            SELECT DISTINCT p
            FROM Project p LEFT JOIN p.members member
            WHERE p.owner.developerId = :developerId
               OR member.developer.developerId = :developerId
            """)
    List<Project> findForDeveloper(@Param("developerId") Long developerId);

    @Query("""
            SELECT COUNT(DISTINCT p.projectId)
            FROM Project p LEFT JOIN p.members member
            WHERE p.owner.developerId = :developerId
               OR member.developer.developerId = :developerId
            """)
    long countForDeveloper(@Param("developerId") Long developerId);
}
