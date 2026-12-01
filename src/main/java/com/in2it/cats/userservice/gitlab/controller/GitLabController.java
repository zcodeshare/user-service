
package com.in2it.cats.userservice.gitlab.controller;

import com.in2it.cats.userservice.gitlab.dto.GitLabConnectionRequestDTO;
import com.in2it.cats.userservice.gitlab.dto.GitLabConnectionResponseDTO;
import com.in2it.cats.userservice.gitlab.dto.GitLabProjectResponseDTO;
import com.in2it.cats.userservice.gitlab.service.GitLabService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/gitlab")
@RequiredArgsConstructor
public class GitLabController {

    private final GitLabService gitLabService;

    @PostMapping("/test-connection")
    public ResponseEntity<GitLabConnectionResponseDTO> testConnection(
            @Valid @RequestBody GitLabConnectionRequestDTO requestDTO) {

        GitLabConnectionResponseDTO responseDTO =
                gitLabService.testConnection(requestDTO.getAccessToken());

        ResponseEntity<GitLabConnectionResponseDTO> response =
                ResponseEntity.ok(responseDTO);

        return response;
    }

    @GetMapping("/groups/{groupPath}/projects")
    public ResponseEntity<List<GitLabProjectResponseDTO>> getGroupProjects(
            @RequestHeader("PRIVATE-TOKEN") String accessToken,
            @PathVariable String groupPath) {

        List<GitLabProjectResponseDTO> projectList =
                gitLabService.getGroupProjects(accessToken, groupPath);

        ResponseEntity<List<GitLabProjectResponseDTO>> response =
                ResponseEntity.ok(projectList);

        return response;
    }

    @GetMapping("/projects/{projectId}")
    public ResponseEntity<GitLabProjectResponseDTO> getProjectDetails(
            @RequestHeader("PRIVATE-TOKEN") String accessToken,
            @PathVariable Long projectId) {

        GitLabProjectResponseDTO responseDTO =
                gitLabService.getProjectDetails(accessToken, projectId);

        ResponseEntity<GitLabProjectResponseDTO> response =
                ResponseEntity.ok(responseDTO);

        return response;
    }

    @GetMapping("/projects/{projectId}/branches")
    public ResponseEntity<List<Map<String, Object>>> getProjectBranches(
            @RequestHeader("PRIVATE-TOKEN") String accessToken,
            @PathVariable Long projectId) {

        List<Map<String, Object>> branches =
                gitLabService.getProjectBranches(accessToken, projectId);

        ResponseEntity<List<Map<String, Object>>> response =
                ResponseEntity.ok(branches);

        return response;
    }

    @GetMapping("/projects/{projectId}/repository/tree")
    public ResponseEntity<List<Map<String, Object>>> getRepositoryTree(
            @RequestHeader("PRIVATE-TOKEN") String accessToken,
            @PathVariable Long projectId,
            @RequestParam(required = false) String path,
            @RequestParam(required = false) String ref) {

        List<Map<String, Object>> repositoryTree =
                gitLabService.getRepositoryTree(
                        accessToken, projectId, path, ref);

        ResponseEntity<List<Map<String, Object>>> response =
                ResponseEntity.ok(repositoryTree);

        return response;
    }
}
