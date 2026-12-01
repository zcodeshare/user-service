
package com.in2it.cats.userservice.gitlab.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GitLabConnectionResponseDTO {

    private boolean connected;
    private Long gitLabUserId;
    private String username;
    private String name;
    private String message;
}
