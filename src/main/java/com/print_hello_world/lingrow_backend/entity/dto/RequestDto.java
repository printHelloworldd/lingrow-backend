package com.print_hello_world.lingrow_backend.entity.dto;

import java.util.List;

import lombok.Data;

@Data
public class RequestDto {
    private final String language;
    private final String languageLvl;
    private final List<String> words;
    private final String appUserId;
}
