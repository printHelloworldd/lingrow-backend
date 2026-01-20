package com.print_hello_world.lingrow_backend.infrastructure.secret;

import java.util.Map;

import org.springframework.stereotype.Component;
import org.springframework.vault.core.VaultTemplate;
import org.springframework.vault.core.VaultKeyValueOperationsSupport.KeyValueBackend;
import org.springframework.vault.support.VaultResponse;

import com.print_hello_world.lingrow_backend.config.secret.SecretProvider;

@Component
public class VaultSecretProvider implements SecretProvider {
    private VaultTemplate vaultTemplate;

    public VaultSecretProvider(VaultTemplate vaultTemplate) {
        this.vaultTemplate = vaultTemplate;
    }

    @Override
    public String getSecret(String key) throws NullPointerException {
        final VaultResponse response = vaultTemplate.opsForKeyValue("secret", KeyValueBackend.KV_2).get("data");

        if (response == null) {
            throw new NullPointerException("Secret at path 'data' not found in Vault");
        }

        final Map<String, Object> data = response.getData();
        if (data == null) {
            throw new NullPointerException("Data at path 'data' not found in Vault");
        }

        return data.get(key).toString();
    }

}
