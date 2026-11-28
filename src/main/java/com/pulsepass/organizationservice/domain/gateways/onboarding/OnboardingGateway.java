package com.pulsepass.organizationservice.domain.gateways.onboarding;

import com.pulsepass.organizationservice.domain.gateways.onboarding.dtos.DeleteLegalPersonCollaboratorsInputDTO;
import com.pulsepass.organizationservice.domain.gateways.onboarding.dtos.GetPersonInputDTO;
import com.pulsepass.organizationservice.domain.gateways.onboarding.dtos.GetPersonOutputDTO;
import com.pulsepass.organizationservice.domain.gateways.onboarding.dtos.ListLegalPersonCollaboratorsInputDTO;
import com.pulsepass.organizationservice.domain.gateways.onboarding.dtos.ListLegalPersonCollaboratorsOutputDTO;

public interface OnboardingGateway {

    GetPersonOutputDTO getPerson(GetPersonInputDTO input);

    ListLegalPersonCollaboratorsOutputDTO listLegalPersonCollaborators(ListLegalPersonCollaboratorsInputDTO input);

    void deleteLegalPersonCollaborators(DeleteLegalPersonCollaboratorsInputDTO input);
}
