package com.print_hello_world.lingrow_backend.config.secret;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.print_hello_world.lingrow_backend.infrastructure.secret.DockerSecretProvider;

@Configuration
public class SecretConfig {

    @Bean
    public SecretProvider secretProvider() {
        return new DockerSecretProvider();
    }
}
