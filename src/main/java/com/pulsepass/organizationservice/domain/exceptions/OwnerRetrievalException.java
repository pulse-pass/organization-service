package com.pulsepass.organizationservice.domain.exceptions;

public class OwnerRetrievalException extends DomainException {

    public OwnerRetrievalException() {
        super("Organization owner could not be retrieved");
    }

    @Override
    public String getCode() {
        return "ORG00008";
    }

    @Override
    public String getMessageKey() {
        return "error.organization.owner_retrieval";
    }
}
