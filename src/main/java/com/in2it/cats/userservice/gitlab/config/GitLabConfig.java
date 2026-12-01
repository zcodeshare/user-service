
package com.in2it.cats.userservice.gitlab.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class GitLabConfig {

    @Bean
    public RestTemplate gitLabRestTemplate() {

        RestTemplate restTemplate = new RestTemplate();

        return restTemplate;
    }
}
