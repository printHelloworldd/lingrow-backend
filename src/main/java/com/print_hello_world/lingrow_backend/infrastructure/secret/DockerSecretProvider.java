package com.print_hello_world.lingrow_backend.infrastructure.secret;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.springframework.stereotype.Component;

import com.print_hello_world.lingrow_backend.config.secret.SecretProvider;
import com.print_hello_world.lingrow_backend.exception.ReadDockerSecretException;
import com.print_hello_world.lingrow_backend.exception.SecretNotFoundException;

@Component
public class DockerSecretProvider implements SecretProvider {

    @Override
    public String getSecret(String key) {
        try {
            Path path = Path.of("/run/secrets/secret");

            List<String> lines = Files.readAllLines(path);

            for (String line : lines) {
                if (line.startsWith(key + "=")) {
                    return line.substring((key + "=").length()).trim();
                }
            }

            throw new SecretNotFoundException("Secret not found: " + key);

        } catch (IOException e) {
            throw new ReadDockerSecretException();
        }
    }
}
