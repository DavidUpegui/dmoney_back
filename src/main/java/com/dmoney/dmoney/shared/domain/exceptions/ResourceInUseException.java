package com.dmoney.dmoney.shared.domain.exceptions;

import java.util.Map;

public class ResourceInUseException extends DomainException {

    private final Map<String, Object> details;

    public ResourceInUseException(String resource, String detail) {
        this(resource, detail, Map.of());
    }

    public ResourceInUseException(String resource, String detail, Map<String, Object> details) {
        super(resource + " is in use: " + detail);
        this.details = details;
    }

    public Map<String, Object> details() {
        return details;
    }
}
