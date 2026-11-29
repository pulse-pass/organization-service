package com.pulsepass.organizationservice.integration;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.organizationservice.common.CnpjGenerator;
import com.pulsepass.organizationservice.common.SetupTools;
import io.restassured.response.Response;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TestGetInternalOrganization extends BaseIntegrationTest {

    private static final String GET_INTERNAL_ORGANIZATION = "/organization/internal/organizations/{organization_key}";

    @Test
    void getInternalOrganization_pendingOrganization_returnsFiveFields() {
        String legalPersonKey = UUID.randomUUID().toString();
        String documentNumber = CnpjGenerator.generateCnpj();
        String name = "Producoes Exemplo Ltda";
        String organizationKey = SetupTools
                .createOrganization(internalToken, legalPersonKey, documentNumber, name)
                .getString("organization_key");

        Response response = given()
                    .header(INTERNAL_TOKEN_HEADER, internalToken)
                .when()
                    .get(GET_INTERNAL_ORGANIZATION, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getMap("$")).hasSize(5);
        assertThat(response.jsonPath().getString("organization_key")).isEqualTo(organizationKey);
        assertThat(response.jsonPath().getString("legal_person_key")).isEqualTo(legalPersonKey);
        assertThat(response.jsonPath().getString("document_number")).isEqualTo(documentNumber);
        assertThat(response.jsonPath().getString("name")).isEqualTo(name);
        assertThat(response.jsonPath().getString("organization_status")).isEqualTo("PENDING");
    }

    @Test
    void getInternalOrganization_approvedOrganization_returnsApprovedStatus() {
        String legalPersonKey = UUID.randomUUID().toString();
        String organizationKey = SetupTools
                .createOrganization(
                        internalToken, legalPersonKey, CnpjGenerator.generateCnpj(), "Producoes Exemplo Ltda")
                .getString("organization_key");
        SetupTools.approveOrganization(internalToken, legalPersonKey, organizationKey);

        Response response = given()
                    .header(INTERNAL_TOKEN_HEADER, internalToken)
                .when()
                    .get(GET_INTERNAL_ORGANIZATION, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getString("organization_key")).isEqualTo(organizationKey);
        assertThat(response.jsonPath().getString("legal_person_key")).isEqualTo(legalPersonKey);
        assertThat(response.jsonPath().getString("organization_status")).isEqualTo("APPROVED");
    }

    @Test
    void getInternalOrganization_adminRoleWithoutToken_returnsOk() {
        String organizationKey = SetupTools
                .createOrganization(
                        internalToken, UUID.randomUUID().toString(), CnpjGenerator.generateCnpj(),
                        "Producoes Exemplo Ltda")
                .getString("organization_key");

        Response response = given()
                    .header("selected-user-roles", "admin")
                .when()
                    .get(GET_INTERNAL_ORGANIZATION, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getString("organization_key")).isEqualTo(organizationKey);
    }

    @Test
    void getInternalOrganization_unknownOrganizationKey_returnsNotFound() {
        Response response = given()
                    .header(INTERNAL_TOKEN_HEADER, internalToken)
                .when()
                    .get(GET_INTERNAL_ORGANIZATION, UUID.randomUUID().toString())
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.jsonPath().getString("code")).isEqualTo("ORG00002");
        assertThat(response.jsonPath().getList("extra_fields")).isEmpty();
    }

    @Test
    void getInternalOrganization_missingInternalToken_returnsUnauthorized() {
        String organizationKey = SetupTools
                .createOrganization(
                        internalToken, UUID.randomUUID().toString(), CnpjGenerator.generateCnpj(),
                        "Producoes Exemplo Ltda")
                .getString("organization_key");

        Response response = given()
                .when()
                    .get(GET_INTERNAL_ORGANIZATION, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00401");
    }

    @Test
    void getInternalOrganization_wrongInternalToken_returnsUnauthorized() {
        String organizationKey = SetupTools
                .createOrganization(
                        internalToken, UUID.randomUUID().toString(), CnpjGenerator.generateCnpj(),
                        "Producoes Exemplo Ltda")
                .getString("organization_key");

        Response response = given()
                    .header(INTERNAL_TOKEN_HEADER, "wrong-" + internalToken)
                .when()
                    .get(GET_INTERNAL_ORGANIZATION, organizationKey)
                .then()
                    .extract().response();

        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(response.jsonPath().getString("code")).isEqualTo("GEN00401");
    }
}
