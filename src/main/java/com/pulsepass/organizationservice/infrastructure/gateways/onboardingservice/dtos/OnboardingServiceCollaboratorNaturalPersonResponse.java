package com.pulsepass.organizationservice.infrastructure.gateways.onboardingservice.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OnboardingServiceCollaboratorNaturalPersonResponse(
        @JsonProperty("email") String email,
        @JsonProperty("person") OnboardingServicePersonResponse person
) {
}
