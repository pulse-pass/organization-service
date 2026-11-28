package com.pulsepass.organizationservice.unit.domain.exceptions;

import static org.assertj.core.api.Assertions.assertThat;

import com.pulsepass.organizationservice.domain.exceptions.DomainException;
import com.pulsepass.organizationservice.domain.exceptions.OwnerRetrievalException;
import org.junit.jupiter.api.Test;

class OwnerRetrievalExceptionTest {

    @Test
    void new_default_exposesCodeAndMessageKey() {
        var exception = new OwnerRetrievalException();

        assertThat(exception).isInstanceOf(DomainException.class);
        assertThat(exception.getCode()).isEqualTo("ORG00008");
        assertThat(exception.getMessageKey()).isEqualTo("error.organization.owner_retrieval");
        assertThat(exception.getMessage()).isEqualTo("Organization owner could not be retrieved");
    }
}
