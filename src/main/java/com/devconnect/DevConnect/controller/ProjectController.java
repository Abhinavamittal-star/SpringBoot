package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectPatchRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ProjectSummaryDTO;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequestDTO;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<List<ProjectSummaryDTO>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long id) {
        return ResponseEntity.of(projectService.getProjectById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProjectSummaryDTO>> getProjectsBySkill(
            @RequestParam String skill) {
        return ResponseEntity.ok(projectService.getProjectsBySkill(skill));
    }

    @GetMapping("/developers/{id}")
    public ResponseEntity<List<ProjectSummaryDTO>> getProjectsByDeveloperId(@PathVariable Long id) {
        return ResponseEntity.of(projectService.getProjectsByDeveloperId(id));
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody CreateProjectRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.createProject(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> replaceProject(
            @PathVariable Long id,
            @Valid @RequestBody ReplaceProjectRequestDTO request) {
        return ResponseEntity.of(projectService.replaceProject(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponse> patchProject(
            @PathVariable Long id,
            @RequestBody ProjectPatchRequestDTO request) {
        return ResponseEntity.of(projectService.patchProject(id, request));
    }
}
