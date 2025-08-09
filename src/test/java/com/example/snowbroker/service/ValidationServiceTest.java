package com.example.snowbroker.service;

import com.example.snowbroker.client.SnowClient;
import com.example.snowbroker.exception.SnowException;
import com.example.snowbroker.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ValidationServiceTest {

    @Mock
    private SnowClient snowClient;

    @InjectMocks
    private ValidationService service;

    // Incident tests
    @Test
    void givenOpenIncident_whenValidateIncident_shouldBeValid() {
        Incident inc = Incident.builder().number("INC1").state("1").build();

        var validated = service.validateIncident(inc);

        assertThat(validated.isValid()).isTrue();
    }

    @Test
    void givenClosedIncident_whenValidateIncident_shouldThrow() {
        Incident inc = Incident.builder().number("INC1").state("7").build();

        assertThatThrownBy(() -> service.validateIncident(inc))
                .isInstanceOf(SnowException.class);
    }

    // Change record fetched then validated
    @Test
    void givenValidChange_whenFetchAndValidateChangeRecord_shouldBeValid() {
        ChangeRecord cr = ChangeRecord.builder()
                .number("CHG1")
                .state("-2")
                .startDate("2000-01-01 00:00:00")
                .endDate("2099-01-02 00:00:00")
                .assignmentGroup(RefValue.builder().value("abcd").build())
                .build();

        when(snowClient.getChangeRecord("CHG1")).thenReturn(cr);
        when(snowClient.getAssignmentGroup("abcd")).thenReturn(AssignmentGroup.builder().sysId("abcd").name("MyGroup").build());

        var validated = service.fetchAndValidateChangeRecord("MyGroup", "CHG1");

        assertThat(validated.isValid()).isTrue();
    }

    @Test
    void givenChangeAssignedToDifferentGroup_whenFetchAndValidateChangeRecord_shouldThrow() {
        ChangeRecord cr = ChangeRecord.builder()
                .number("CHG1")
                .state("-2")
                .startDate("2000-01-01 00:00:00")
                .endDate("2099-01-02 00:00:00")
                .assignmentGroup(RefValue.builder().value("abcd").build())
                .build();

        when(snowClient.getChangeRecord("CHG1")).thenReturn(cr);
        when(snowClient.getAssignmentGroup("abcd")).thenReturn(AssignmentGroup.builder().sysId("abcd").name("OtherGroup").build());

        assertThatThrownBy(() -> service.fetchAndValidateChangeRecord("MyGroup", "CHG1"))
                .isInstanceOf(SnowException.class);
    }

    // Direct body validation, covering invalid state and date branches
    @Test
    void givenInvalidStateChange_whenValidateChangeRecord_shouldThrow() {
        ChangeRecord cr = ChangeRecord.builder()
                .number("CHG1")
                .state("99")
                .startDate("2000-01-01 00:00:00")
                .endDate("2099-01-02 00:00:00")
                .assignmentGroup(RefValue.builder().value("abcd").build())
                .build();

        assertThatThrownBy(() -> service.validateChangeRecord(cr, "MyGroup"))
                .isInstanceOf(SnowException.class);
    }

    @Test
    void givenFutureStartChange_whenValidateChangeRecord_shouldThrow() {
        ChangeRecord cr = ChangeRecord.builder()
                .number("CHG1")
                .state("-2")
                .startDate("2099-01-01 00:00:00")
                .endDate("2099-01-02 00:00:00")
                .assignmentGroup(RefValue.builder().value("abcd").build())
                .build();

        assertThatThrownBy(() -> service.validateChangeRecord(cr, "MyGroup"))
                .isInstanceOf(SnowException.class);
    }

    @Test
    void givenExpiredChange_whenValidateChangeRecord_shouldThrow() {
        ChangeRecord cr = ChangeRecord.builder()
                .number("CHG1")
                .state("-2")
                .startDate("2000-01-01 00:00:00")
                .endDate("2000-01-02 00:00:00")
                .assignmentGroup(RefValue.builder().value("abcd").build())
                .build();

        assertThatThrownBy(() -> service.validateChangeRecord(cr, "MyGroup"))
                .isInstanceOf(SnowException.class);
    }

    // Credentials flows
    @Test
    void givenValidChange_whenValidateChangeAndGetCreds_shouldReturnCredentials() {
        ChangeRecord cr = ChangeRecord.builder()
                .number("CHG1")
                .state("-2")
                .startDate("2000-01-01 00:00:00")
                .endDate("2099-01-02 00:00:00")
                .assignmentGroup(RefValue.builder().value("abcd").build())
                .build();

        when(snowClient.getChangeRecord("CHG1")).thenReturn(cr);
        when(snowClient.getAssignmentGroup("abcd"))
                .thenReturn(AssignmentGroup.builder().sysId("abcd").name("MyGroup").build());

        CredentialsResponse resp = service.validateChangeAndGetCreds("MyGroup", "CHG1");

        assertThat(resp.isValid()).isTrue();
    }

    @Test
    void givenValidIncident_whenValidateIncidentAndGetCreds_shouldReturnCredentials() {
        Incident inc = Incident.builder().number("INC1").state("1").build();

        when(snowClient.getIncident("INC1")).thenReturn(inc);

        CredentialsResponse resp = service.validateIncidentAndGetCreds("INC1");

        assertThat(resp.isValid()).isTrue();
    }

    @Test
    void givenValidIncident_whenFetchAndValidateIncident_shouldBeValid() {
        Incident inc = Incident.builder().number("INC1").state("2").build();

        when(snowClient.getIncident("INC1")).thenReturn(inc);

        var validated = service.fetchAndValidateIncident("INC1");

        assertThat(validated.isValid()).isTrue();
    }

    @Test
    void givenInvalidIncidentState_whenFetchAndValidateIncident_shouldThrow() {
        Incident inc = Incident.builder().number("INC1").state("7").build();

        when(snowClient.getIncident("INC1")).thenReturn(inc);

        assertThatThrownBy(() -> service.fetchAndValidateIncident("INC1"))
                .isInstanceOf(SnowException.class);
    }
}


