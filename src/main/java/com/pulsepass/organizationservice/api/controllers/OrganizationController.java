package com.pulsepass.organizationservice.api.controllers;

import com.pulsepass.organizationservice.api.responses.CreateInternalOrganizationResponse;
import com.pulsepass.organizationservice.api.responses.GetInternalOrganizationResponse;
import com.pulsepass.organizationservice.api.responses.ListInternalOrganizationsResponse;
import com.pulsepass.organizationservice.api.responses.ListOrganizationsResponse;
import com.pulsepass.organizationservice.api.responses.UpdateInternalOrganizationResponse;
import com.pulsepass.organizationservice.api.responses.pagination.PaginatedResponse;
import com.pulsepass.organizationservice.api.responses.pagination.PaginationResponse;
import com.pulsepass.organizationservice.api.schemas.CreateOrganizationSchema;
import com.pulsepass.organizationservice.api.schemas.UpdateOrganizationSchema;
import com.pulsepass.organizationservice.api.validators.InternalRequestValidator;
import com.pulsepass.organizationservice.application.services.OrganizationService;
import com.pulsepass.organizationservice.domain.entities.OrganizationStatusEnum;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrganizationController {

    private final OrganizationService organizationService;
    private final InternalRequestValidator internalRequestValidator;

    public OrganizationController(
            OrganizationService organizationService,
            InternalRequestValidator internalRequestValidator
    ) {
        this.organizationService = organizationService;
        this.internalRequestValidator = internalRequestValidator;
    }

    @PostMapping("/organization/internal/organizations")
    public ResponseEntity<CreateInternalOrganizationResponse> createOrganization(
            @RequestHeader(value = "internal-token", required = false) String internalToken,
            @RequestHeader(value = "selected-user-roles", required = false) String selectedUserRoles,
            @Valid @RequestBody CreateOrganizationSchema request
    ) {
        internalRequestValidator.validateInternalTokenOrAdmin(internalToken, selectedUserRoles);
        var organization = organizationService.createOrganization(request.toDTO());
        return ResponseEntity.status(201).body(CreateInternalOrganizationResponse.fromEntity(organization));
    }

    @PatchMapping("/organization/internal/organizations/{organization_key}")
    public ResponseEntity<UpdateInternalOrganizationResponse> updateOrganization(
            @RequestHeader(value = "internal-token", required = false) String internalToken,
            @RequestHeader(value = "selected-user-roles", required = false) String selectedUserRoles,
            @PathVariable("organization_key") String organizationKey,
            @Valid @RequestBody UpdateOrganizationSchema request
    ) {
        internalRequestValidator.validateInternalTokenOrAdmin(internalToken, selectedUserRoles);
        var organization = organizationService.updateOrganization(organizationKey, request.toDTO());
        return ResponseEntity.ok(UpdateInternalOrganizationResponse.fromEntity(organization));
    }

    @DeleteMapping("/organization/internal/organizations/{organization_key}")
    public ResponseEntity<Void> deleteOrganization(
            @RequestHeader(value = "internal-token", required = false) String internalToken,
            @RequestHeader(value = "selected-user-roles", required = false) String selectedUserRoles,
            @PathVariable("organization_key") String organizationKey
    ) {
        internalRequestValidator.validateInternalTokenOrAdmin(internalToken, selectedUserRoles);
        organizationService.deleteOrganization(organizationKey);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/organization/internal/organizations/{organization_key}")
    public ResponseEntity<GetInternalOrganizationResponse> getInternalOrganization(
            @RequestHeader(value = "internal-token", required = false) String internalToken,
            @RequestHeader(value = "selected-user-roles", required = false) String selectedUserRoles,
            @PathVariable("organization_key") String organizationKey
    ) {
        internalRequestValidator.validateInternalTokenOrAdmin(internalToken, selectedUserRoles);
        var organization = organizationService.getInternalOrganization(organizationKey);
        return ResponseEntity.ok(GetInternalOrganizationResponse.fromEntity(organization));
    }

    @GetMapping("/organization/organizations")
    public ResponseEntity<PaginatedResponse<ListOrganizationsResponse>> listOrganizations(
            @RequestHeader(value = "selected-agent-key", required = false) String selectedAgentKey,
            @RequestParam(name = "page", defaultValue = "1") @Min(1) Integer page,
            @RequestParam(name = "page_size", defaultValue = "30") @Min(1) @Max(100) Integer pageSize
    ) {
        internalRequestValidator.validateSelectedAgentKey(selectedAgentKey);
        var organizations = organizationService.listOrganizations(selectedAgentKey, page, pageSize);
        var data = organizations.stream().map(ListOrganizationsResponse::fromEntity).toList();
        return ResponseEntity.ok(new PaginatedResponse<>(data, new PaginationResponse(page, pageSize)));
    }

    @GetMapping("/organization/internal/organizations")
    public ResponseEntity<PaginatedResponse<ListInternalOrganizationsResponse>> listInternalOrganizations(
            @RequestHeader(value = "internal-token", required = false) String internalToken,
            @RequestHeader(value = "selected-user-roles", required = false) String selectedUserRoles,
            @RequestParam(name = "organization_status", required = false) OrganizationStatusEnum organizationStatus,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "document_number", required = false) String documentNumber,
            @RequestParam(name = "page", defaultValue = "1") @Min(1) Integer page,
            @RequestParam(name = "page_size", defaultValue = "30") @Min(1) @Max(100) Integer pageSize
    ) {
        internalRequestValidator.validateInternalTokenOrAdmin(internalToken, selectedUserRoles);
        var organizations = organizationService.listInternalOrganizations(
                organizationStatus, name, documentNumber, page, pageSize);
        var data = organizations.stream().map(ListInternalOrganizationsResponse::fromEntity).toList();
        return ResponseEntity.ok(new PaginatedResponse<>(data, new PaginationResponse(page, pageSize)));
    }
}
