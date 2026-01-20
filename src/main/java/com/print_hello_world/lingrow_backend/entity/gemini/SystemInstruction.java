package com.print_hello_world.lingrow_backend.entity.gemini;

import java.util.List;

public class SystemInstruction {
    private List<Part> parts;

    public List<Part> getParts() {
        return parts;
    }

    public void setParts(List<Part> parts) {
        this.parts = parts;
    }
}
