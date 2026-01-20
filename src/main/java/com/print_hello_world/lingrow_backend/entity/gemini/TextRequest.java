package com.print_hello_world.lingrow_backend.entity.gemini;

import java.util.List;

public class TextRequest {
    private SystemInstruction systemInstruction;
    private List<Content> contents;

    public SystemInstruction getSystemInstruction() {
        return systemInstruction;
    }

    public void setSystemInstruction(SystemInstruction systemInstruction) {
        this.systemInstruction = systemInstruction;
    }

    public List<Content> getContents() {
        return contents;
    }

    public void setContents(List<Content> contents) {
        this.contents = contents;
    }
}
