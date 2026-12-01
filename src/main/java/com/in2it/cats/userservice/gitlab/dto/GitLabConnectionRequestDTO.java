
package com.in2it.cats.userservice.gitlab.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GitLabConnectionRequestDTO {

    @NotBlank(message = "GitLab access token is required")
    private String accessToken;

    private String groupPath;
}
