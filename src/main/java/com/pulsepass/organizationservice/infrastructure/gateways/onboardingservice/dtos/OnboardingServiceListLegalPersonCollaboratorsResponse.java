package com.pulsepass.organizationservice.infrastructure.gateways.onboardingservice.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OnboardingServiceListLegalPersonCollaboratorsResponse(
        @JsonProperty("data") List<OnboardingServiceLegalPersonCollaboratorResponse> data
) {
}
