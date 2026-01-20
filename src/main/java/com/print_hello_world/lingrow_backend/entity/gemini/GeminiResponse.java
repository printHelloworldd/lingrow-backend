package com.print_hello_world.lingrow_backend.entity.gemini;

import java.util.List;

import lombok.Data;

@Data
public class GeminiResponse {
    private List<Candidate> candidates;
}
