package com.pulsepass.organizationservice.domain.gateways.onboarding.dtos;

public record ListLegalPersonCollaboratorsInputDTO(String legalPersonKey, String collaboratorRole, int pageSize) {
}
