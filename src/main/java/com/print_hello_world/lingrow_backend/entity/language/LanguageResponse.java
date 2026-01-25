package com.print_hello_world.lingrow_backend.entity.language;

import java.util.Map;

import lombok.Data;

@Data
public class LanguageResponse {
    private final Map<String, String> data;

    public Map<String, String> getData() {
        return data;
    }
}
