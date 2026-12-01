
package com.in2it.cats.userservice.gitlab.service.impl;

import com.in2it.cats.userservice.gitlab.dto.GitLabConnectionResponseDTO;
import com.in2it.cats.userservice.gitlab.dto.GitLabProjectResponseDTO;
import com.in2it.cats.userservice.gitlab.service.GitLabService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class GitLabServiceImpl implements GitLabService {

    private static final String GITLAB_API_URL =
            "https://gitlab.com/api/v4";

    private final RestTemplate restTemplate;

    public GitLabServiceImpl(RestTemplate gitLabRestTemplate) {
        this.restTemplate = gitLabRestTemplate;
    }

    private HttpEntity<Void> getRequestEntity(String accessToken) {

        HttpHeaders headers = new HttpHeaders();
        headers.set("PRIVATE-TOKEN", accessToken);

        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        return requestEntity;
    }

    @Override
    public GitLabConnectionResponseDTO testConnection(String accessToken) {

        String url = GITLAB_API_URL + "/user";

        try {

            ResponseEntity<Map<String, Object>> response =
                    restTemplate.exchange(
                            url,
                            HttpMethod.GET,
                            getRequestEntity(accessToken),
                            new ParameterizedTypeReference<Map<String, Object>>() {}
                    );

            Map<String, Object> user = response.getBody();

            GitLabConnectionResponseDTO responseDTO =
                    new GitLabConnectionResponseDTO();

            responseDTO.setConnected(true);
            responseDTO.setGitLabUserId(
                    Long.valueOf(user.get("id").toString()));
            responseDTO.setUsername((String) user.get("username"));
            responseDTO.setName((String) user.get("name"));
            responseDTO.setMessage("GitLab connection successful");

            return responseDTO;

        } catch (HttpStatusCodeException exception) {

            log.error("GitLab authentication failed: {}",
                    exception.getStatusCode());

            GitLabConnectionResponseDTO responseDTO =
                    new GitLabConnectionResponseDTO();

            responseDTO.setConnected(false);
            responseDTO.setMessage("GitLab authentication failed: "
                    + exception.getStatusCode());

            return responseDTO;

        } catch (ResourceAccessException exception) {

            log.error("Unable to connect to GitLab", exception);

            GitLabConnectionResponseDTO responseDTO =
                    new GitLabConnectionResponseDTO();

            responseDTO.setConnected(false);
            responseDTO.setMessage("Unable to reach GitLab API");

            return responseDTO;
        }
    }

    @Override
    public List<GitLabProjectResponseDTO> getGroupProjects(
            String accessToken, String groupPath) {

        String encodedGroupPath =
                UriUtils.encodePathSegment(
                        groupPath, StandardCharsets.UTF_8);

        String url = GITLAB_API_URL + "/groups/"
                + encodedGroupPath + "/projects?per_page=100";

        ResponseEntity<List<Map<String, Object>>> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        getRequestEntity(accessToken),
                        new ParameterizedTypeReference<List<Map<String, Object>>>() {}
                );

        List<GitLabProjectResponseDTO> projectList = new ArrayList<>();

        if (response.getBody() != null) {
            for (Map<String, Object> project : response.getBody()) {

                GitLabProjectResponseDTO projectDTO =
                        mapProjectResponse(project);

                projectList.add(projectDTO);
            }
        }

        return projectList;
    }

    @Override
    public GitLabProjectResponseDTO getProjectDetails(
            String accessToken, Long projectId) {

        String url = GITLAB_API_URL + "/projects/" + projectId;

        ResponseEntity<Map<String, Object>> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        getRequestEntity(accessToken),
                        new ParameterizedTypeReference<Map<String, Object>>() {}
                );

        GitLabProjectResponseDTO projectDTO =
                mapProjectResponse(response.getBody());

        return projectDTO;
    }

    @Override
    public List<Map<String, Object>> getProjectBranches(
            String accessToken, Long projectId) {

        String url = GITLAB_API_URL + "/projects/"
                + projectId + "/repository/branches?per_page=100";

        ResponseEntity<List<Map<String, Object>>> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        getRequestEntity(accessToken),
                        new ParameterizedTypeReference<List<Map<String, Object>>>() {}
                );

        List<Map<String, Object>> branches = response.getBody();

        return branches != null ? branches : new ArrayList<>();
    }

    @Override
    public List<Map<String, Object>> getRepositoryTree(
            String accessToken, Long projectId, String path, String ref) {

        UriComponentsBuilder uriBuilder =
                UriComponentsBuilder.fromUriString(
                                GITLAB_API_URL + "/projects/"
                                        + projectId + "/repository/tree")
                        .queryParam("per_page", 100);

        if (path != null && !path.isBlank()) {
            uriBuilder.queryParam("path", path);
        }

        if (ref != null && !ref.isBlank()) {
            uriBuilder.queryParam("ref", ref);
        }

        String url = uriBuilder.build().encode().toUriString();

        ResponseEntity<List<Map<String, Object>>> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        getRequestEntity(accessToken),
                        new ParameterizedTypeReference<List<Map<String, Object>>>() {}
                );

        List<Map<String, Object>> repositoryTree = response.getBody();

        return repositoryTree != null
                ? repositoryTree : new ArrayList<>();
    }

    private GitLabProjectResponseDTO mapProjectResponse(
            Map<String, Object> project) {

        GitLabProjectResponseDTO projectDTO =
                new GitLabProjectResponseDTO();

        if (project == null) {
            return projectDTO;
        }

        projectDTO.setId(Long.valueOf(project.get("id").toString()));
        projectDTO.setName((String) project.get("name"));
        projectDTO.setNameWithNamespace(
                (String) project.get("name_with_namespace"));
        projectDTO.setPath((String) project.get("path"));
        projectDTO.setPathWithNamespace(
                (String) project.get("path_with_namespace"));
        projectDTO.setDescription((String) project.get("description"));
        projectDTO.setWebUrl((String) project.get("web_url"));
        projectDTO.setHttpUrlToRepo(
                (String) project.get("http_url_to_repo"));
        projectDTO.setDefaultBranch(
                (String) project.get("default_branch"));
        projectDTO.setVisibility((String) project.get("visibility"));

        return projectDTO;
    }
}
