
package com.in2it.cats.userservice.gitlab.service;

import com.in2it.cats.userservice.gitlab.dto.GitLabConnectionResponseDTO;
import com.in2it.cats.userservice.gitlab.dto.GitLabProjectResponseDTO;

import java.util.List;
import java.util.Map;

public interface GitLabService {

    GitLabConnectionResponseDTO testConnection(String accessToken);

    List<GitLabProjectResponseDTO> getGroupProjects(
            String accessToken, String groupPath);

    GitLabProjectResponseDTO getProjectDetails(
            String accessToken, Long projectId);

    List<Map<String, Object>> getProjectBranches(
            String accessToken, Long projectId);

    List<Map<String, Object>> getRepositoryTree(
            String accessToken, Long projectId, String path, String ref);
}
