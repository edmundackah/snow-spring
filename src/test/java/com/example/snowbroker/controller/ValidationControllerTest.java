package com.example.snowbroker.controller;

import com.example.snowbroker.exception.SnowException;
import com.example.snowbroker.model.CredentialsResponse;
import com.example.snowbroker.model.ValidatedChangeRecord;
import com.example.snowbroker.model.ValidatedIncident;
import com.example.snowbroker.service.ValidationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@WebMvcTest(controllers = ValidationController.class)
class ValidationControllerUnitTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    ValidationService validationService;

    @Test
    void givenIncident_whenGet_shouldReturnOk() throws Exception {
        ValidatedIncident vi = new ValidatedIncident();
        vi.setValid(true);

        Mockito.when(validationService.fetchAndValidateIncident(anyString()))
                .thenReturn(vi);

        mockMvc.perform(get("/incident/INC1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void givenMissingIncident_whenGet_shouldReturnNotFound() throws Exception {
        Mockito.when(validationService.fetchAndValidateIncident(anyString()))
                .thenThrow(new SnowException(404, "Not Found", "Couldn't find an incident with the supplied reference"));

        mockMvc.perform(get("/incident/INC_MISSING").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void givenChange_whenGet_shouldReturnOk() throws Exception {
        ValidatedChangeRecord vcr = new ValidatedChangeRecord();
        vcr.setValid(true);

        Mockito.when(validationService.fetchAndValidateChangeRecord(anyString(), anyString()))
                .thenReturn(vcr);

        mockMvc.perform(get("/change/MyGroup/CHG1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void givenMissingChange_whenGet_shouldReturnNotFound() throws Exception {
        Mockito.when(validationService.fetchAndValidateChangeRecord(anyString(), anyString()))
                .thenThrow(new SnowException(404, "Not Found", "Couldn't find a change record with the supplied reference"));

        mockMvc.perform(get("/change/MyGroup/CHG_MISSING").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void givenValidChange_whenValidateChange_shouldReturnOk() throws Exception {
        CredentialsResponse resp = CredentialsResponse.builder()
                .valid(true)
                .credentials(CredentialsResponse.Credentials.builder().id("id").key("key").build())
                .build();

        Mockito.when(validationService.validateChangeAndGetCreds(anyString(), anyString()))
                .thenReturn(resp);

        mockMvc.perform(get("/validate/change/MyGroup/CHG1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void givenMissingChange_whenValidateChange_shouldReturnNotFound() throws Exception {
        Mockito.when(validationService.validateChangeAndGetCreds(anyString(), anyString()))
                .thenThrow(new SnowException(404, "Not Found", "Couldn't find a change record with the supplied reference"));

        mockMvc.perform(get("/validate/change/MyGroup/CHG_MISSING").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void givenValidIncident_whenValidateIncident_shouldReturnOk() throws Exception {
        CredentialsResponse resp = CredentialsResponse.builder()
                .valid(true)
                .credentials(CredentialsResponse.Credentials.builder().id("id").key("key").build())
                .build();

        Mockito.when(validationService.validateIncidentAndGetCreds(anyString()))
                .thenReturn(resp);

        mockMvc.perform(get("/validate/incident/INC1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void givenMissingIncident_whenValidateIncident_shouldReturnNotFound() throws Exception {
        Mockito.when(validationService.validateIncidentAndGetCreds(anyString()))
                .thenThrow(new SnowException(404, "Not Found", "Couldn't find an incident with the supplied reference"));

        mockMvc.perform(get("/validate/incident/INC_MISSING").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}
