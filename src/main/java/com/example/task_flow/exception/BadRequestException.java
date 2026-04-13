package com.example.task_flow.exception;

import java.util.Map;

public class BadRequestException extends RuntimeException {
    private final Map<String, String> fields;

    public BadRequestException(String message) {
        super(message);
        this.fields = null;
    }

    public BadRequestException(String message, Map<String, String> fields) {
        super(message);
        this.fields = fields;
    }

    public Map<String, String> getFields() {
        return fields;
    }
}
