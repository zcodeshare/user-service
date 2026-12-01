
package com.in2it.cats.userservice.gitlab.dto;

import lombok.Data;

@Data
public class GitLabProjectResponseDTO {

    private Long id;
    private String name;
    private String nameWithNamespace;
    private String path;
    private String pathWithNamespace;
    private String description;
    private String webUrl;
    private String httpUrlToRepo;
    private String defaultBranch;
    private String visibility;
}
