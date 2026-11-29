package com.pulsepass.organizationservice.api.responses;

import com.pulsepass.organizationservice.domain.entities.Organization;

public record GetInternalOrganizationResponse(
        String organizationKey,
        String legalPersonKey,
        String documentNumber,
        String name,
        String organizationStatus
) {

    public static GetInternalOrganizationResponse fromEntity(Organization organization) {
        return new GetInternalOrganizationResponse(
                organization.getOrganizationKey(),
                organization.getLegalPersonKey(),
                organization.getDocumentNumber(),
                organization.getName(),
                organization.getOrganizationStatus().getEnumerator()
        );
    }
}
