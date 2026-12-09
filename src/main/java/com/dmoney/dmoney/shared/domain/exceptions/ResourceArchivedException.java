package com.dmoney.dmoney.shared.domain.exceptions;

public class ResourceArchivedException extends DomainException {
    public ResourceArchivedException(String resource) {
        super(resource + " is archived");
    }
}
